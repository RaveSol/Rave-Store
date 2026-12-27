package app.ravestore

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * GitHub REST API client. No networking library: HttpURLConnection +
 * org.json. Note the unauthenticated limit of 60 requests/hour; the
 * catalog is bundled, so the API is only called for detail views and
 * update checks.
 */
object GitHubApi {

    /** Fetches the latest release and picks the best APK asset. Network: call on IO. */
    fun fetchLatestRelease(owner: String, repo: String): ReleaseInfo {
        val url = URL("https://api.github.com/repos/$owner/$repo/releases/latest")
        val conn = url.openConnection() as HttpURLConnection
        conn.connectTimeout = 15_000
        conn.readTimeout = 15_000
        conn.setRequestProperty("Accept", "application/vnd.github+json")
        conn.setRequestProperty("User-Agent", "RaveStore/0.4.0 (Android)")
        try {
            val code = conn.responseCode
            if (code == 404) throw LocalizedException(R.string.error_no_release)
            if (code == 403) throw LocalizedException(R.string.error_rate_limit)
            if (code !in 200..299) throw LocalizedException(R.string.error_github_http, code)
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            val assets = json.optJSONArray("assets")
                ?: throw LocalizedException(R.string.error_no_files)
            val apk = pickApk(assets)
                ?: throw LocalizedException(R.string.error_no_apk)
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
     * APK choice: debug APKs are skipped; arm64-v8a > universal >
     * no-ABI > the rest. Returns (file name, size, download URL).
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
