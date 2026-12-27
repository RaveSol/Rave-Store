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

/** APK indirme + sistem kurulum ekranını açma. */
object Installer {

    /** Bilinmeyen kaynaklardan kurulum izni var mı? (minSdk 26 olduğu için her zaman kontrol edilir) */
    fun canInstall(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.canRequestPackageInstalls()
        } else {
            true
        }
    }

    /** Kullanıcıyı "bilinmeyen uygulamaları kur" ayarına gönderir. */
    fun openInstallPermissionSettings(context: Context) {
        val intent = Intent(
            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
            Uri.parse("package:${context.packageName}")
        )
        context.startActivity(intent)
    }

    /**
     * APK'yı cacheDir/apks altına indirir. onProgress: 0f..1f (boyut bilinmiyorsa -1f).
     * Ağ işi: IO thread'de çağır.
     */
    fun downloadApk(
        context: Context,
        downloadUrl: String,
        fileName: String,
        isCancelled: () -> Boolean = { false },
        onProgress: (Float) -> Unit
    ): File {
        val dir = File(context.cacheDir, "apks").apply { mkdirs() }
        // Dosya adını güvenli hale getir
        val safeName = fileName.replace(Regex("[^A-Za-z0-9._-]"), "_")
            .ifBlank { "app.apk" }
        val outFile = File(dir, safeName)
        var conn = URL(downloadUrl).openConnection() as HttpURLConnection
        conn.connectTimeout = 15_000
        conn.readTimeout = 30_000
        conn.setRequestProperty("User-Agent", "RaveStore/0.3.0 (Android)")
        // GitHub indirme linkleri yönlendirme yapar; HttpURLConnection
        // aynı protokolde otomatik takip eder, etmezse elle takip et.
        var redirects = 0
        while (conn.responseCode in 301..308 && redirects < 5) {
            val location = conn.getHeaderField("Location")
                ?: throw Exception("İndirme yönlendirmesi bozuk.")
            conn.disconnect()
            conn = URL(location).openConnection() as HttpURLConnection
            conn.connectTimeout = 15_000
            conn.readTimeout = 30_000
            conn.setRequestProperty("User-Agent", "RaveStore/0.3.0 (Android)")
            redirects++
        }
        try {
            val code = conn.responseCode
            if (code !in 200..299) throw Exception("İndirme hatası: HTTP $code")
            val total = conn.contentLengthLong
            conn.inputStream.use { input ->
                outFile.outputStream().use { output ->
                    val buffer = ByteArray(64 * 1024)
                    var downloaded = 0L
                    while (true) {
                        if (isCancelled()) {
                            throw kotlinx.coroutines.CancellationException("İndirme iptal edildi")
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
            // Yarım kalan dosyayı bırakma (iptal/hata)
            outFile.delete()
            throw e
        } finally {
            conn.disconnect()
        }
        return outFile
    }

    /** İndirilen APK için sistem kurulum ekranını açar. */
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

    /** Kurulu sürüm adı; kurulu değilse veya paket bilinmiyorsa null. */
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
     * Basit güncelleme karşılaştırması: release etiketi (örn. "v1.2.3")
     * kurulu sürümden farklıysa güncelleme var sayılır.
     * Sınırı: etiket ile versionName formatı farklı projelerde yanlış
     * pozitif verebilir; README'de not edildi.
     */
    fun hasUpdate(installedVersion: String?, latestTag: String): Boolean {
        if (installedVersion == null || latestTag.isBlank()) return false
        val installed = installedVersion.trim().removePrefix("v").removePrefix("V")
        val latest = latestTag.trim().removePrefix("v").removePrefix("V")
        if (installed == latest) return false
        // Etiket "1.2.3-beta" gibi ek içeriyorsa ana sürüm eşitse güncelleme sayma
        if (latest.startsWith(installed)) return false
        return true
    }
}
