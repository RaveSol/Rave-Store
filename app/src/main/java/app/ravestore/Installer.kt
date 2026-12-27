package app.ravestore

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/** APK downloading plus opening the system install screen. */
object Installer {

    /** Whether installs from unknown sources are allowed (minSdk 26, so always checked). */
    fun canInstall(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.canRequestPackageInstalls()
        } else {
            true
        }
    }

    /** Sends the user to the "install unknown apps" setting. */
    fun openInstallPermissionSettings(context: Context) {
        val intent = Intent(
            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
            Uri.parse("package:${context.packageName}")
        )
        context.startActivity(intent)
    }

    /**
     * Downloads the APK into cacheDir/apks. onProgress: 0f..1f
     * (-1f when the size is unknown). Network: call on IO.
     */
    fun downloadApk(
        context: Context,
        downloadUrl: String,
        fileName: String,
        isCancelled: () -> Boolean = { false },
        onProgress: (Float) -> Unit
    ): File {
        val dir = File(context.cacheDir, "apks").apply { mkdirs() }
        // Make the file name safe
        val safeName = fileName.replace(Regex("[^A-Za-z0-9._-]"), "_")
            .ifBlank { "app.apk" }
        val outFile = File(dir, safeName)
        var conn = URL(downloadUrl).openConnection() as HttpURLConnection
        conn.connectTimeout = 15_000
        conn.readTimeout = 30_000
        conn.setRequestProperty("User-Agent", "RaveStore/0.8.0 (Android)")
        // GitHub download links redirect; HttpURLConnection follows
        // same-protocol redirects itself, otherwise follow manually.
        var redirects = 0
        while (conn.responseCode in 301..308 && redirects < 5) {
            val location = conn.getHeaderField("Location")
                ?: throw LocalizedException(R.string.error_bad_redirect)
            conn.disconnect()
            conn = URL(location).openConnection() as HttpURLConnection
            conn.connectTimeout = 15_000
            conn.readTimeout = 30_000
            conn.setRequestProperty("User-Agent", "RaveStore/0.8.0 (Android)")
            redirects++
        }
        try {
            val code = conn.responseCode
            if (code !in 200..299) throw LocalizedException(R.string.error_download_http, code)
            val total = conn.contentLengthLong
            conn.inputStream.use { input ->
                outFile.outputStream().use { output ->
                    val buffer = ByteArray(64 * 1024)
                    var downloaded = 0L
                    while (true) {
                        if (isCancelled()) {
                            throw kotlinx.coroutines.CancellationException("Download cancelled")
                        }
                        val read = input.read(buffer)
                        if (read == -1) break
                        output.write(buffer, 0, read)
                        downloaded += read
                        onProgress(if (total > 0) downloaded.toFloat() / total else -1f)
                    }
                }
            }
        } catch (e: Exception) {
            // Do not leave a partial file behind (cancel/error)
            outFile.delete()
            throw e
        } finally {
            conn.disconnect()
        }
        return outFile
    }

    /** Opens the system install screen for a downloaded APK. */
    fun launchInstall(context: Context, apkFile: File) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    /** Installed version name; null if not installed or package unknown. */
    fun installedVersion(context: Context, packageName: String): String? {
        if (packageName.isBlank()) return null
        return try {
            val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageInfo(
                    packageName,
                    PackageManager.PackageInfoFlags.of(0)
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(packageName, 0)
            }
            info.versionName ?: "?"
        } catch (e: PackageManager.NameNotFoundException) {
            null
        }
    }

    /**
     * Update check: numeric comparison (see [Versions]), so an
     * installed "14.0.46-next" is not offered "v13.6.0" as an
     * update. Only when neither side has a usable number do we
     * fall back to "different string means update".
     */
    fun hasUpdate(installedVersion: String?, latestTag: String): Boolean {
        if (installedVersion == null || latestTag.isBlank()) return false
        val installed = installedVersion.trim().removePrefix("v").removePrefix("V")
        val latest = latestTag.trim().removePrefix("v").removePrefix("V")
        if (installed == latest) return false
        if (installed.any { it.isDigit() } && latest.any { it.isDigit() }) {
            return Versions.isNewer(installed, latest)
        }
        if (latest.startsWith(installed)) return false
        return true
    }
}
