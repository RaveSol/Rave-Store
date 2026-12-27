package app.ravestore

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/**
 * GitHub REST API client. No networking library: HttpURLConnection +
 * org.json. Note the unauthenticated limit of 60 requests/hour; the
 * catalog is bundled, so the API is only called for detail views and
 * update checks.
 */
object GitHubApi {

    /** Natural file-name order: "2.png" before "10.png". */
    private val naturalOrder = Comparator<String> { a, b ->
        val chunksA = Regex("\\d+|\\D+").findAll(a.lowercase()).map { it.value }.toList()
        val chunksB = Regex("\\d+|\\D+").findAll(b.lowercase()).map { it.value }.toList()
        var result = 0
        for (i in 0 until minOf(chunksA.size, chunksB.size)) {
            val x = chunksA[i]
            val y = chunksB[i]
            result = if (x.first().isDigit() && y.first().isDigit()) {
                x.toLong().compareTo(y.toLong())
            } else {
                x.compareTo(y)
            }
            if (result != 0) break
        }
        if (result != 0) result else chunksA.size.compareTo(chunksB.size)
    }

    // Latest-release cache: reopening a detail page (or the update
    // check having just run) does not hit the network again.
    private val releaseCache = mutableMapOf<String, ReleaseInfo>()

    /**
     * Fetches the latest release and picks the best APK asset.
     * Network: call on IO. Cached per repo unless [forceRefresh]
     * (manual update checks pass true).
     */
    fun fetchLatestRelease(
        owner: String,
        repo: String,
        forceRefresh: Boolean = false
    ): ReleaseInfo {
        val cacheKey = "$owner/$repo"
        if (!forceRefresh) {
            synchronized(releaseCache) { releaseCache[cacheKey]?.let { return it } }
        }
        val url = URL("https://api.github.com/repos/$owner/$repo/releases/latest")
        val conn = url.openConnection() as HttpURLConnection
        conn.connectTimeout = 15_000
        conn.readTimeout = 15_000
        conn.setRequestProperty("Accept", "application/vnd.github+json")
        conn.setRequestProperty("User-Agent", "RaveStore/0.7.0 (Android)")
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
            val release = ReleaseInfo(
                tag = json.optString("tag_name"),
                name = json.optString("name"),
                publishedAt = json.optString("published_at"),
                notes = json.optString("body"),
                apkName = apk.first,
                apkSizeBytes = apk.second,
                downloadUrl = apk.third
            )
            synchronized(releaseCache) { releaseCache[cacheKey] = release }
            return release
        } finally {
            conn.disconnect()
        }
    }

    // Release-list cache for the version picker, per repo.
    private val releaseListCache = mutableMapOf<String, List<ReleaseOption>>()

    /**
     * Recent releases for the version picker, newest first. Versions
     * without an installable APK are included with a null release so
     * the picker can show them as unavailable. Network: call on IO.
     */
    fun fetchReleases(owner: String, repo: String): List<ReleaseOption> {
        val cacheKey = "$owner/$repo"
        synchronized(releaseListCache) {
            releaseListCache[cacheKey]?.let { return it }
        }
        val url = URL(
            "https://api.github.com/repos/$owner/$repo/releases?per_page=30"
        )
        val conn = url.openConnection() as HttpURLConnection
        conn.connectTimeout = 15_000
        conn.readTimeout = 15_000
        conn.setRequestProperty("Accept", "application/vnd.github+json")
        conn.setRequestProperty("User-Agent", "RaveStore/0.7.0 (Android)")
        try {
            val code = conn.responseCode
            if (code == 404) throw LocalizedException(R.string.error_no_release)
            if (code == 403 || code == 429) {
                throw LocalizedException(R.string.error_rate_limit)
            }
            if (code !in 200..299) {
                throw LocalizedException(R.string.error_github_http, code)
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val array = org.json.JSONArray(body)
            val options = mutableListOf<ReleaseOption>()
            for (i in 0 until array.length()) {
                val json = array.getJSONObject(i)
                if (json.optBoolean("draft", false)) continue
                val assets = json.optJSONArray("assets")
                val apk = assets?.let { pickApk(it) }
                options.add(
                    ReleaseOption(
                        tag = json.optString("tag_name"),
                        name = json.optString("name"),
                        publishedAt = json.optString("published_at"),
                        prerelease = json.optBoolean("prerelease", false),
                        release = apk?.let {
                            ReleaseInfo(
                                tag = json.optString("tag_name"),
                                name = json.optString("name"),
                                publishedAt = json.optString("published_at"),
                                notes = json.optString("body"),
                                apkName = it.first,
                                apkSizeBytes = it.second,
                                downloadUrl = it.third
                            )
                        }
                    )
                )
            }
            synchronized(releaseListCache) {
                releaseListCache[cacheKey] = options
            }
            return options
        } finally {
            conn.disconnect()
        }
    }

    private fun getJson(url: String): String? {
        val conn = URL(url).openConnection() as HttpURLConnection
        conn.connectTimeout = 15_000
        conn.readTimeout = 15_000
        conn.setRequestProperty("Accept", "application/vnd.github+json")
        conn.setRequestProperty("User-Agent", "RaveStore/0.7.0 (Android)")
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
     * All phone screenshots from the repo's fastlane metadata, if
     * any. Tries the common layouts; returns an empty list when
     * there are none (the detail page then hides the section).
     * Every image in the folder is returned, in natural file-name
     * order (1, 2, … 10), not just the first few.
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
                val named = mutableListOf<Pair<String, String>>()
                for (i in 0 until array.length()) {
                    val item = array.getJSONObject(i)
                    val name = item.optString("name")
                    val lower = name.lowercase()
                    if (lower.endsWith(".png") || lower.endsWith(".jpg") ||
                        lower.endsWith(".jpeg") || lower.endsWith(".webp")
                    ) {
                        item.optString("download_url")
                            .takeIf { it.isNotBlank() }
                            ?.let { named.add(name to it) }
                    }
                }
                if (named.isNotEmpty()) {
                    result = named
                        .sortedWith(compareBy(naturalOrder) { it.first })
                        .map { it.second }
                        .distinct()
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

    /**
     * Searches GitHub for Android-app repositories matching [query],
     * most-starred first. The first page tries `topic:android` (repos
     * that tag themselves as Android apps); when that finds almost
     * nothing, it retries with a broader name/description search so
     * untagged apps still show up. Later pages reuse the query that
     * worked ([effectiveQuery] from the previous page).
     *
     * The unauthenticated search limit is 10 requests/minute; hitting
     * it throws a [LocalizedException] with a readable message.
     * Network: call on IO.
     */
    fun searchRepos(
        query: String,
        page: Int = 1,
        effectiveQuery: String? = null
    ): GitHubSearchPage {
        val clean = query.trim()
        if (effectiveQuery != null) {
            return runSearch(effectiveQuery, page)
        }
        val topicQuery = "$clean topic:android"
        val first = runSearch(topicQuery, page)
        if (first.totalCount >= 5 || page > 1) return first
        val broadQuery = "$clean in:name,description"
        val broad = runSearch(broadQuery, page)
        return if (broad.totalCount > first.totalCount) broad else first
    }

    private fun runSearch(effectiveQuery: String, page: Int): GitHubSearchPage {
        val encoded = URLEncoder.encode(effectiveQuery, "UTF-8")
        val url = URL(
            "https://api.github.com/search/repositories" +
                "?q=$encoded&sort=stars&order=desc&per_page=30&page=$page"
        )
        val conn = url.openConnection() as HttpURLConnection
        conn.connectTimeout = 15_000
        conn.readTimeout = 15_000
        conn.setRequestProperty("Accept", "application/vnd.github+json")
        conn.setRequestProperty("User-Agent", "RaveStore/0.7.0 (Android)")
        try {
            val code = conn.responseCode
            if (code == 403 || code == 429) {
                throw LocalizedException(R.string.error_search_rate_limit)
            }
            if (code !in 200..299) {
                throw LocalizedException(R.string.error_github_http, code)
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            val items = json.optJSONArray("items")
            val results = mutableListOf<GitHubRepoResult>()
            if (items != null) {
                for (i in 0 until items.length()) {
                    val item = items.getJSONObject(i)
                    if (item.optBoolean("archived", false)) continue
                    val ownerObj = item.optJSONObject("owner") ?: continue
                    val owner = ownerObj.optString("login")
                    val repo = item.optString("name")
                    if (owner.isBlank() || repo.isBlank()) continue
                    results.add(
                        GitHubRepoResult(
                            owner = owner,
                            repo = repo,
                            description = item.optString("description"),
                            stars = item.optInt("stargazers_count"),
                            language = item.optString("language"),
                            avatarUrl = ownerObj.optString("avatar_url")
                        )
                    )
                }
            }
            return GitHubSearchPage(
                results = results,
                totalCount = json.optInt("total_count"),
                effectiveQuery = effectiveQuery,
                page = page
            )
        } finally {
            conn.disconnect()
        }
    }
}
