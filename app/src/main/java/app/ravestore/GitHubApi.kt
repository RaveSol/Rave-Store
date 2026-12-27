package app.ravestore

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * GitHub REST API istemcisi. Ekstra ağ kütüphanesi yok:
 * HttpURLConnection + org.json.
 * Not: Kimliksiz istek sınırı saatte 60; katalog gömülü olduğu için
 * API sadece detay/güncelleme kontrolünde çağrılır.
 */
object GitHubApi {

    class ApiException(message: String) : Exception(message)

    /** Son release'i getirir ve en uygun APK asset'ini seçer. Ağ işi: IO thread'de çağır. */
    fun fetchLatestRelease(owner: String, repo: String): ReleaseInfo {
        val url = URL("https://api.github.com/repos/$owner/$repo/releases/latest")
        val conn = url.openConnection() as HttpURLConnection
        conn.connectTimeout = 15_000
        conn.readTimeout = 15_000
        conn.setRequestProperty("Accept", "application/vnd.github+json")
        conn.setRequestProperty("User-Agent", "RaveStore/0.1.0 (Android)")
        try {
            val code = conn.responseCode
            if (code == 404) throw ApiException("Bu repo için yayınlanmış release bulunamadı.")
            if (code == 403) throw ApiException("GitHub istek sınırına takıldık, biraz sonra tekrar dene.")
            if (code !in 200..299) throw ApiException("GitHub hatası: HTTP $code")
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            val assets = json.optJSONArray("assets")
                ?: throw ApiException("Release içinde dosya yok.")
            val apk = pickApk(assets)
                ?: throw ApiException("Son release içinde APK dosyası yok.")
            return ReleaseInfo(
                tag = json.optString("tag_name"),
                name = json.optString("name"),
                publishedAt = json.optString("published_at"),
                notes = json.optString("body"),
                apkName = apk.first,
                apkSizeBytes = apk.second,
                downloadUrl = apk.third
            )
        } finally {
            conn.disconnect()
        }
    }

    /**
     * APK seçimi: debug APK elenir; arm64-v8a > universal > abi'siz > diğerleri.
     * Dönen üçlü: (dosya adı, boyut, indirme URL'si)
     */
    private fun pickApk(assets: org.json.JSONArray): Triple<String, Long, String>? {
        data class Candidate(val name: String, val size: Long, val url: String, val score: Int)
        val candidates = mutableListOf<Candidate>()
        for (i in 0 until assets.length()) {
            val a = assets.getJSONObject(i)
            val name = a.optString("name")
            val lower = name.lowercase()
            if (!lower.endsWith(".apk")) continue
            if ("debug" in lower) continue
            val score = when {
                "arm64" in lower -> 100
                "universal" in lower -> 90
                "armeabi" in lower || "x86" in lower -> 10
                else -> 50
            }
            candidates.add(
                Candidate(
                    name = name,
                    size = a.optLong("size"),
                    url = a.optString("browser_download_url"),
                    score = score
                )
            )
        }
        val best = candidates.maxByOrNull { it.score } ?: return null
        return Triple(best.name, best.size, best.url)
    }
}
