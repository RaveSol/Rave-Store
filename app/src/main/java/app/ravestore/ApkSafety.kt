package app.ravestore

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageInstaller
import android.content.pm.PackageManager
import android.os.Build
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.security.MessageDigest
import java.util.zip.ZipInputStream

/**
 * APK integrity + signing checks and split-bundle installation.
 *
 * Before any downloaded file reaches the system installer we hash it
 * (SHA-256), parse it with PackageManager and compare its signing
 * certificate(s) with the already-installed copy of the same package.
 * Android refuses to update an app whose signer changed ("package
 * conflicts with an existing package"), so a mismatch is surfaced as
 * a clear warning first instead of that cryptic system error.
 *
 * Split bundles (.apkm/.xapk/.apks) are plain zips of .apk parts;
 * they are extracted to the cache and installed in one
 * PackageInstaller session. Single .apk files keep the existing
 * ACTION_VIEW flow untouched.
 */
object ApkSafety {

    private val bundleExtensions = listOf(".apkm", ".xapk", ".apks")

    fun isBundle(fileName: String): Boolean =
        bundleExtensions.any { fileName.lowercase().endsWith(it) }

    /** Result of inspecting a downloaded file. Call on IO. */
    data class Inspection(
        val file: File,
        /** Extracted .apk parts for bundles; empty for a single APK. */
        val parts: List<File>,
        val packageName: String,
        val versionName: String,
        /** SHA-256 of the downloaded file itself, lowercase hex. */
        val sha256: String,
        /** SHA-256 fingerprints of the new file's signer cert(s). */
        val signerSha256: Set<String>,
        /** Signer fingerprints of the installed copy; empty if absent. */
        val installedSignerSha256: Set<String>
    ) {
        val isBundle: Boolean get() = parts.isNotEmpty()

        /** Installed copy exists but was signed with a different key. */
        val signerMismatch: Boolean
            get() = installedSignerSha256.isNotEmpty() &&
                signerSha256.isNotEmpty() &&
                installedSignerSha256.intersect(signerSha256).isEmpty()
    }

    /** "a1b2c3d4…9f8e7d6c" short form for dialogs and popups. */
    fun shortHash(hex: String): String =
        if (hex.length > 20) hex.take(8) + "…" + hex.takeLast(8) else hex

    fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(64 * 1024)
            while (true) {
                val read = input.read(buffer)
                if (read == -1) break
                digest.update(buffer, 0, read)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    private fun sha256(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes)
            .joinToString("") { "%02x".format(it) }

    /**
     * Hash + parse [file]. Throws [LocalizedException] with
     * error_corrupt_apk when the file cannot be parsed as an APK
     * (or a bundle without usable .apk parts), so a corrupt download
     * never reaches the installer. Network-free; call on IO.
     */
    fun inspect(context: Context, file: File): Inspection {
        if (!file.exists() || file.length() == 0L) {
            throw LocalizedException(R.string.error_corrupt_apk)
        }
        val parts = if (isBundle(file.name)) extractBundle(context, file)
        else emptyList()
        // For a bundle the base APK carries the package identity.
        val base = if (parts.isEmpty()) file else pickBaseApk(parts)
        val info = archiveInfo(context, base)
            ?: throw LocalizedException(R.string.error_corrupt_apk)
        val packageName = info.packageName.orEmpty()
        if (packageName.isBlank()) {
            throw LocalizedException(R.string.error_corrupt_apk)
        }
        val installed = installedInfo(context, packageName)
        return Inspection(
            file = file,
            parts = parts,
            packageName = packageName,
            versionName = info.versionName.orEmpty(),
            sha256 = sha256(file),
            signerSha256 = signerFingerprints(info),
            installedSignerSha256 = installed
                ?.let { signerFingerprints(it) } ?: emptySet()
        )
    }

    private fun signingFlags(): Int =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            PackageManager.GET_SIGNING_CERTIFICATES
        } else {
            @Suppress("DEPRECATION")
            PackageManager.GET_SIGNATURES
        }

    private fun archiveInfo(context: Context, apk: File): PackageInfo? =
        try {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageArchiveInfo(
                apk.absolutePath, signingFlags()
            )
        } catch (e: Exception) {
            null
        }

    private fun installedInfo(
        context: Context,
        packageName: String
    ): PackageInfo? = try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.packageManager.getPackageInfo(
                packageName,
                PackageManager.PackageInfoFlags.of(
                    signingFlags().toLong()
                )
            )
        } else {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(
                packageName, signingFlags()
            )
        }
    } catch (e: PackageManager.NameNotFoundException) {
        null
    } catch (e: Exception) {
        null
    }

    private fun signerFingerprints(info: PackageInfo): Set<String> {
        val certs: List<ByteArray> =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val signingInfo = info.signingInfo ?: return emptySet()
                val signers = if (signingInfo.hasMultipleSigners()) {
                    signingInfo.apkContentsSigners
                } else {
                    // Single signer: include the rotation history so a
                    // legitimately rotated key still matches.
                    signingInfo.signingCertificateHistory
                }
                signers?.map { it.toByteArray() } ?: emptyList()
            } else {
                @Suppress("DEPRECATION")
                info.signatures?.map { it.toByteArray() } ?: emptyList()
            }
        return certs.map { sha256(it) }.toSet()
    }

    /**
     * Unzips the .apk parts of a bundle into cacheDir/bundles/<hash>.
     * Only .apk entries are kept, names are reduced to their base
     * name (no path traversal), and size/count are capped so a
     * hostile zip cannot fill the disk.
     */
    private fun extractBundle(context: Context, bundle: File): List<File> {
        val dir = File(
            File(context.cacheDir, "bundles"),
            bundle.nameWithoutExtension.replace(
                Regex("[^A-Za-z0-9._-]"), "_"
            ) + "-" + bundle.length()
        )
        if (dir.exists()) dir.deleteRecursively()
        dir.mkdirs()
        val parts = mutableListOf<File>()
        var totalBytes = 0L
        try {
            ZipInputStream(bundle.inputStream().buffered()).use { zip ->
                var entry = zip.nextEntry
                while (entry != null) {
                    val baseName = entry.name.substringAfterLast('/')
                        .substringAfterLast('\\')
                    if (!entry.isDirectory &&
                        baseName.lowercase().endsWith(".apk") &&
                        baseName.isNotBlank()
                    ) {
                        if (parts.size >= 100) {
                            throw LocalizedException(
                                R.string.error_corrupt_apk
                            )
                        }
                        var out = File(dir, baseName)
                        var suffix = 1
                        while (out.exists()) {
                            out = File(
                                dir,
                                baseName.removeSuffix(".apk") +
                                    "-$suffix.apk"
                            )
                            suffix++
                        }
                        // Belt and braces against traversal: the
                        // output must stay inside the bundle dir.
                        if (!out.canonicalPath.startsWith(
                                dir.canonicalPath + File.separator
                            )
                        ) {
                            throw LocalizedException(
                                R.string.error_corrupt_apk
                            )
                        }
                        out.outputStream().use { output ->
                            val buffer = ByteArray(64 * 1024)
                            while (true) {
                                val read = zip.read(buffer)
                                if (read == -1) break
                                totalBytes += read
                                if (totalBytes > 1024L * 1024 * 1024) {
                                    throw LocalizedException(
                                        R.string.error_corrupt_apk
                                    )
                                }
                                output.write(buffer, 0, read)
                            }
                        }
                        if (out.length() > 0) parts.add(out)
                    }
                    zip.closeEntry()
                    entry = zip.nextEntry
                }
            }
        } catch (e: LocalizedException) {
            throw e
        } catch (e: Exception) {
            throw LocalizedException(R.string.error_corrupt_apk)
        }
        if (parts.isEmpty()) {
            throw LocalizedException(R.string.error_no_apk_in_bundle)
        }
        return parts
    }

    /** base.apk / master.apk if present, else the largest part. */
    private fun pickBaseApk(parts: List<File>): File =
        parts.firstOrNull {
            val name = it.name.lowercase()
            name == "base.apk" || name == "master.apk"
        } ?: parts.maxByOrNull { it.length() } ?: parts.first()

    /**
     * Launches the install for an inspected file: single APKs use
     * the existing system screen; bundles go through one
     * PackageInstaller session with every part. Call on IO for
     * bundles (parts are copied into the session).
     */
    fun launchInstall(context: Context, inspection: Inspection) {
        if (!inspection.isBundle) {
            Installer.launchInstall(context, inspection.file)
            return
        }
        val installer = context.packageManager.packageInstaller
        val params = PackageInstaller.SessionParams(
            PackageInstaller.SessionParams.MODE_FULL_INSTALL
        )
        if (inspection.packageName.isNotBlank()) {
            params.setAppPackageName(inspection.packageName)
        }
        val sessionId = installer.createSession(params)
        try {
            installer.openSession(sessionId).use { session ->
                for (part in inspection.parts) {
                    session.openWrite(
                        part.name, 0, part.length()
                    ).use { output ->
                        part.inputStream().use { input ->
                            input.copyTo(output)
                        }
                        session.fsync(output)
                    }
                }
                val intent = Intent(
                    context, InstallResultReceiver::class.java
                ).apply {
                    action = InstallResultReceiver.ACTION
                    putExtra(
                        InstallResultReceiver.EXTRA_APP_NAME,
                        inspection.packageName
                    )
                }
                val flags = PendingIntent.FLAG_UPDATE_CURRENT or
                    if (Build.VERSION.SDK_INT >=
                        Build.VERSION_CODES.S
                    ) {
                        // The system fills in the status extras.
                        PendingIntent.FLAG_MUTABLE
                    } else {
                        0
                    }
                val pending = PendingIntent.getBroadcast(
                    context, sessionId, intent, flags
                )
                session.commit(pending.intentSender)
            }
        } catch (e: Exception) {
            try {
                installer.abandonSession(sessionId)
            } catch (_: Exception) {
            }
            throw e
        }
    }
}

/**
 * One pending install request, shown by the root composable's
 * InstallGateHost: it inspects the file, warns on signer mismatch,
 * and only then launches the installer. Every install button in
 * the app goes through here so no path skips the safety check.
 */
object InstallFlow {
    data class Request(val id: Long, val file: File)

    private val _requests = MutableStateFlow<Request?>(null)
    val requests: StateFlow<Request?> = _requests.asStateFlow()
    private var nextId = 0L

    fun request(file: File) {
        _requests.value = Request(++nextId, file)
    }

    fun clear(id: Long) {
        if (_requests.value?.id == id) _requests.value = null
    }
}

/**
 * Receives the PackageInstaller session result for split bundles:
 * forwards the system confirmation screen when needed and reports
 * success/failure via the in-app popup and a notification.
 */
class InstallResultReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val localized = LocaleHelper.wrap(context)
        val status = intent.getIntExtra(
            PackageInstaller.EXTRA_STATUS,
            PackageInstaller.STATUS_FAILURE
        )
        when (status) {
            PackageInstaller.STATUS_PENDING_USER_ACTION -> {
                val confirm = if (Build.VERSION.SDK_INT >=
                    Build.VERSION_CODES.TIRAMISU
                ) {
                    intent.getParcelableExtra(
                        Intent.EXTRA_INTENT, Intent::class.java
                    )
                } else {
                    @Suppress("DEPRECATION")
                    intent.getParcelableExtra<Intent>(Intent.EXTRA_INTENT)
                }
                confirm?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                if (confirm != null) {
                    try {
                        context.startActivity(confirm)
                    } catch (e: Exception) {
                        AppMessages.show(
                            localized.getString(R.string.install_failed)
                        )
                    }
                }
            }
            PackageInstaller.STATUS_SUCCESS -> {
                UiSounds.done()
                val message =
                    localized.getString(R.string.install_success)
                AppMessages.show(message)
                DownloadNotifications.showInstallResult(
                    context, message, success = true
                )
            }
            else -> {
                val detail = intent.getStringExtra(
                    PackageInstaller.EXTRA_STATUS_MESSAGE
                )
                val message = if (detail.isNullOrBlank()) {
                    localized.getString(R.string.install_failed)
                } else {
                    localized.getString(
                        R.string.install_failed_detail, detail
                    )
                }
                AppMessages.show(message)
                DownloadNotifications.showInstallResult(
                    context, message, success = false
                )
            }
        }
    }

    companion object {
        const val ACTION = "app.ravestore.INSTALL_RESULT"
        const val EXTRA_APP_NAME = "app_name"
    }
}
