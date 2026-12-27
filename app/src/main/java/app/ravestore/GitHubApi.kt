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
        conn.setRequestProperty("User-Agent", "RaveStore/0.5.0 (Android)")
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

    private fun getJson(url: String): String? {
        val conn = URL(url).openConnection() as HttpURLConnection
        conn.connectTimeout = 15_000
        conn.readTimeout = 15_000
        conn.setRequestProperty("Accept", "application/vnd.github+json")
        conn.setRequestProperty("User-Agent", "RaveStore/0.5.0 (Android)")
        return try {
            if (conn.responseCode in 200..299) {
                conn.inputStream.bufferedReader().use { it.readText() }
            } else {
                null
            }
        } catch (e: Exception) {
            null
        } finally {
            conn.disconnect()
        }
    }

    // Small in-memory caches so reopening a detail page is instant and
    // does not burn the unauthenticated API budget.
    private val repoInfoCache = mutableMapOf<String, RepoInfo?>()
    private val screenshotCache = mutableMapOf<String, List<String>>()

    /** Stars/forks/license/dates for the detail page. Null on failure. */
    fun fetchRepoInfo(owner: String, repo: String): RepoInfo? {
        val key = "$owner/$repo"
        synchronized(repoInfoCache) {
            if (key in repoInfoCache) return repoInfoCache[key]
        }
        val body = getJson("https://api.github.com/repos/$owner/$repo")
        val info = body?.let {
            try {
                val json = JSONObject(it)
                RepoInfo(
                    stars = json.optInt("stargazers_count"),
                    forks = json.optInt("forks_count"),
                    license = json.optJSONObject("license")
                        ?.optString("spdx_id")?.takeIf { id -> id != "NOASSERTION" } ?: "",
                    createdAt = json.optString("created_at").take(10),
                    pushedAt = json.optString("pushed_at").take(10)
                )
            } catch (e: Exception) {
                null
            }
        }
        synchronized(repoInfoCache) { repoInfoCache[key] = info }
        return info
    }

    /**
     * Phone screenshots from the repo's fastlane metadata, if any.
     * Tries the common layouts; returns an empty list when there are
     * none (the detail page then hides the section).
     */
    fun fetchScreenshots(owner: String, repo: String): List<String> {
        val key = "$owner/$repo"
        synchronized(screenshotCache) {
            screenshotCache[key]?.let { return it }
        }
        val dirs = listOf(
            "fastlane/metadata/android/en-US/images/phoneScreenshots",
            "fastlane/metadata/en-US/images/phoneScreenshots",
            "metadata/en-US/images/phoneScreenshots"
        )
        var result: List<String> = emptyList()
        for (dir in dirs) {
            val body = getJson(
                "https://api.github.com/repos/$owner/$repo/contents/$dir"
            ) ?: continue
            try {
                val array = org.json.JSONArray(body)
                val urls = mutableListOf<String>()
                for (i in 0 until array.length()) {
                    val item = array.getJSONObject(i)
                    val name = item.optString("name").lowercase()
                    if (name.endsWith(".png") || name.endsWith(".jpg") ||
                        name.endsWith(".jpeg") || name.endsWith(".webp")
                    ) {
                        item.optString("download_url")
                            .takeIf { it.isNotBlank() }?.let { urls.add(it) }
                    }
                }
                if (urls.isNotEmpty()) {
                    result = urls.sorted().take(10)
                    break
                }
            } catch (e: Exception) {
                // Try the next layout.
            }
        }
        synchronized(screenshotCache) { screenshotCache[key] = result }
        return result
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
