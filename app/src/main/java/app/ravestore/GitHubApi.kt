package app.ravestore

import android.content.Context
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

/**
 * GitHub REST API client. No networking library: HttpURLConnection +
 * org.json.
 *
 * Rate limits are the main constraint: unauthenticated calls are
 * limited to 60/hour per IP (search: 10/minute). Three things keep
 * the app usable inside that budget:
 *
 * 1. A persistent disk cache. Every API response is stored with its
 *    ETag; while it is fresh (TTL per endpoint) no request is made
 *    at all, and revalidation sends If-None-Match, so a 304 answer
 *    does not count against the limit. The cache survives restarts.
 * 2. Stale-if-error: when the limit is used up (or the network is
 *    down), the last saved response is shown instead of an error.
 *    Once the limit is known to be exhausted, no further requests
 *    are even attempted until the reset time.
 * 3. An optional user token (Settings > GitHub) raises the limit to
 *    5000/hour. It is stored only on the device and never exported.
 */
object GitHubApi {

    private const val USER_AGENT = "RaveStore/1.0.1 (Android)"

    private val inFlightLocks = ConcurrentHashMap<String, Any>()

    private fun seg(value: String): String =
        URLEncoder.encode(value, "UTF-8").replace("+", "%20")
    private const val HOUR = 60L * 60 * 1000
    private const val DAY = 24 * HOUR

    // How long a cached response is used without any request.
    private const val TTL_RELEASE = HOUR
    private const val TTL_RELEASES = HOUR
    private const val TTL_REPO_INFO = 6 * HOUR
    private const val TTL_SCREENSHOTS = 7 * DAY
    private const val TTL_SEARCH = 5L * 60 * 1000

    @Volatile
    private var appContext: Context? = null

    /** Call once from Application.onCreate. */
    fun init(context: Context) {
        appContext = context.applicationContext
        // Restore the last known rate-limit state so the settings
        // screen can show it and exhausted limits short-circuit
        // even after a restart.
        SettingsStore.loadRateInfo(context)?.let { info ->
            synchronized(rateLock) {
                coreLimit = info.limit
                coreRemaining = info.remaining
                coreResetEpochSec = info.resetEpochSec
            }
        }
    }

    // ---------------------------------------------------------------
    // Rate-limit state (core API and search have separate budgets)
    // ---------------------------------------------------------------

    private val rateLock = Any()
    private var coreLimit = -1
    private var coreRemaining = -1
    private var coreResetEpochSec = 0L
    private var searchRemaining = -1
    private var searchResetEpochSec = 0L

    /** Snapshot of the core API budget, for the settings screen. */
    data class RateInfo(
        val limit: Int,
        val remaining: Int,
        val resetEpochSec: Long
    )

    fun rateInfo(): RateInfo? = synchronized(rateLock) {
        if (coreLimit < 0 || coreRemaining < 0) {
            null
        } else {
            RateInfo(coreLimit, coreRemaining, coreResetEpochSec)
        }
    }

    /**
     * "HH:mm" reset time for messages, but only when the core
     * budget is actually exhausted. A known future reset with
     * quota left is normal and must not be reported as a limit.
     */
    fun rateResetTimeText(): String? {
        val (remaining, reset) = synchronized(rateLock) {
            coreRemaining to coreResetEpochSec
        }
        if (remaining != 0) return null
        if (reset * 1000 <= System.currentTimeMillis()) return null
        return formatTime(reset)
    }

    /** True when [e] is a core-API rate-limit failure. */
    fun isRateLimitFailure(e: Throwable): Boolean =
        e is LocalizedException &&
            (e.messageRes == R.string.error_rate_limit ||
                e.messageRes == R.string.error_rate_limit_at)

    private fun formatTime(epochSec: Long): String =
        SimpleDateFormat("HH:mm", Locale.getDefault())
            .format(Date(epochSec * 1000))

    /**
     * Forgets the known budget after the token changes, so a fresh
     * token is not blocked by the old unauthenticated exhaustion.
     */
    fun onTokenChanged() {
        synchronized(rateLock) {
            coreLimit = -1
            coreRemaining = -1
            coreResetEpochSec = 0L
            searchRemaining = -1
            searchResetEpochSec = 0L
        }
        appContext?.let { SettingsStore.clearRateInfo(it) }
    }

    private fun recordRateHeaders(conn: HttpURLConnection, search: Boolean) {
        val limit = conn.getHeaderField("X-RateLimit-Limit")?.toIntOrNull()
        val remaining =
            conn.getHeaderField("X-RateLimit-Remaining")?.toIntOrNull()
        val reset = conn.getHeaderField("X-RateLimit-Reset")?.toLongOrNull()
        if (remaining == null || reset == null) return
        // The resource header tells which budget this was; fall back
        // to the caller's knowledge when it is absent.
        val resource = conn.getHeaderField("X-RateLimit-Resource")
        val isSearch = if (resource != null) resource == "search" else search
        synchronized(rateLock) {
            if (isSearch) {
                searchRemaining = remaining
                searchResetEpochSec = reset
            } else {
                if (limit != null) coreLimit = limit
                coreRemaining = remaining
                coreResetEpochSec = reset
            }
        }
        if (!isSearch && limit != null) {
            appContext?.let {
                SettingsStore.saveRateInfo(it, limit, remaining, reset)
            }
        }
    }

    /** True when this budget is known to be exhausted right now. */
    private fun budgetExhausted(search: Boolean): Boolean =
        synchronized(rateLock) {
            val remaining = if (search) searchRemaining else coreRemaining
            val reset = if (search) searchResetEpochSec else coreResetEpochSec
            remaining == 0 && reset * 1000 > System.currentTimeMillis()
        }

    private fun rateLimitException(search: Boolean): LocalizedException {
        val reset = synchronized(rateLock) {
            if (search) searchResetEpochSec else coreResetEpochSec
        }
        val resetText = if (reset * 1000 > System.currentTimeMillis()) {
            formatTime(reset)
        } else {
            null
        }
        return when {
            search && resetText != null -> LocalizedException(
                R.string.error_search_rate_limit_at, resetText
            )
            search -> LocalizedException(R.string.error_search_rate_limit)
            resetText != null -> LocalizedException(
                R.string.error_rate_limit_at, resetText
            )
            else -> LocalizedException(R.string.error_rate_limit)
        }
    }

    // ---------------------------------------------------------------
    // Persistent ETag disk cache
    // ---------------------------------------------------------------

    private class CacheEntry(
        val etag: String?,
        val fetchedAt: Long,
        val status: Int,
        val body: String?
    )

    private class ApiResponse(
        val status: Int,
        val body: String?,
        /** Served from cache because revalidation failed/limited. */
        val stale: Boolean
    )

    private val cacheLock = Any()
    private val memoryCache = mutableMapOf<String, CacheEntry>()

    private fun cacheDir(): File? {
        val context = appContext ?: return null
        return File(context.cacheDir, "api_cache").apply { mkdirs() }
    }

    private fun cacheFile(url: String): File? {
        val dir = cacheDir() ?: return null
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(url.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
        return File(dir, "$digest.json")
    }

    private fun readCache(url: String): CacheEntry? {
        synchronized(cacheLock) { memoryCache[url]?.let { return it } }
        val file = cacheFile(url) ?: return null
        val entry = try {
            if (!file.exists()) return null
            val json = JSONObject(file.readText())
            CacheEntry(
                etag = json.optString("etag").takeIf { it.isNotBlank() },
                fetchedAt = json.optLong("fetchedAt"),
                status = json.optInt("status"),
                body = if (json.isNull("body")) null else json.optString("body")
            )
        } catch (e: Exception) {
            null
        } ?: return null
        synchronized(cacheLock) { memoryCache[url] = entry }
        return entry
    }

    private fun writeCache(url: String, entry: CacheEntry) {
        synchronized(cacheLock) { memoryCache[url] = entry }
        val file = cacheFile(url) ?: return
        try {
            val json = JSONObject()
                .put("url", url)
                .put("etag", entry.etag ?: JSONObject.NULL)
                .put("fetchedAt", entry.fetchedAt)
                .put("status", entry.status)
                .put("body", entry.body ?: JSONObject.NULL)
            val tmp = File(file.parentFile, file.name + ".tmp")
            tmp.writeText(json.toString())
            if (!tmp.renameTo(file)) {
                file.writeText(json.toString())
                tmp.delete()
            }
            pruneCache()
        } catch (e: Exception) {
            // Cache is best-effort; a failed write only costs a
            // future request.
        }
    }

    /** Keeps the cache bounded: oldest entries go first. */
    private fun pruneCache() {
        val dir = cacheDir() ?: return
        val files = dir.listFiles { f -> f.name.endsWith(".json") }
            ?: return
        if (files.size <= 300) return
        files.sortedBy { it.lastModified() }
            .take(files.size - 300)
            .forEach { it.delete() }
    }

    private fun openConnection(url: String): HttpURLConnection {
        val conn = URL(url).openConnection() as HttpURLConnection
        conn.connectTimeout = 15_000
        conn.readTimeout = 15_000
        if (url.startsWith("https://api.github.com/")) {
            conn.setRequestProperty("Accept", "application/vnd.github+json")
            conn.setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
        }
        conn.setRequestProperty("User-Agent", USER_AGENT)
        // Optional user token: stored only on this device, sent only
        // to api.github.com, never logged or exported.
        val token = appContext?.let { SettingsStore.loadGitHubToken(it) }
        if (!token.isNullOrBlank() && url.startsWith("https://api.github.com/")) {
            conn.setRequestProperty("Authorization", "Bearer $token")
        }
        return conn
    }

    /**
     * GET with TTL + ETag revalidation + stale-if-error.
     *
     * Fresh cache returns without a request. Otherwise the request
     * carries If-None-Match when an ETag is known (a 304 does not
     * count against the rate limit). Rate-limit, server and network
     * failures fall back to the cached copy when there is one.
     * [forceRefresh] skips the TTL (manual refresh) but still uses
     * the ETag, so an unchanged answer stays free.
     */
    private fun get(
        url: String,
        ttlMillis: Long,
        forceRefresh: Boolean = false,
        search: Boolean = false,
        web: Boolean = false,
        negativeTtlMillis: Long = ttlMillis
    ): ApiResponse {
        val lock = inFlightLocks.computeIfAbsent(url) { Any() }
        try {
            return synchronized(lock) {
                getLocked(
                    url, ttlMillis, forceRefresh, search, web,
                    negativeTtlMillis
                )
            }
        } finally {
            inFlightLocks.remove(url, lock)
        }
    }

    private fun getLocked(
        url: String,
        ttlMillis: Long,
        forceRefresh: Boolean = false,
        search: Boolean = false,
        web: Boolean = false,
        negativeTtlMillis: Long = ttlMillis
    ): ApiResponse {
        val cached = readCache(url)
        val now = System.currentTimeMillis()
        // A cached 404 may expire sooner than a cached success:
        // a release published minutes later must not stay hidden
        // for the whole success TTL.
        val effectiveTtl =
            if (cached?.status == 404) negativeTtlMillis else ttlMillis
        if (cached != null && !forceRefresh &&
            now - cached.fetchedAt < effectiveTtl
        ) {
            return ApiResponse(cached.status, cached.body, stale = false)
        }
        // Known-exhausted budget: do not even ask until the reset.
        // Web (github.com) requests are not on the API meter.
        if (!web && budgetExhausted(search)) {
            if (cached != null) {
                return ApiResponse(cached.status, cached.body, stale = true)
            }
            throw rateLimitException(search)
        }
        val conn = openConnection(url)
        cached?.etag?.let { conn.setRequestProperty("If-None-Match", it) }
        try {
            val code = conn.responseCode
            recordRateHeaders(conn, search)
            when {
                code == 304 && cached != null -> {
                    // Unchanged; refresh the TTL. 304s are free.
                    writeCache(
                        url,
                        CacheEntry(cached.etag, now, cached.status, cached.body)
                    )
                    return ApiResponse(cached.status, cached.body, stale = false)
                }
                code in 200..299 -> {
                    val body = conn.inputStream.bufferedReader()
                        .use { it.readText() }
                    writeCache(
                        url,
                        CacheEntry(conn.getHeaderField("ETag"), now, code, body)
                    )
                    return ApiResponse(code, body, stale = false)
                }
                code == 404 -> {
                    // Never let a 404 destroy a good cached copy:
                    // serve it stale (its fetchedAt stays old, so
                    // the next call revalidates again).
                    if (cached != null && cached.status in 200..299 &&
                        cached.body != null
                    ) {
                        return ApiResponse(
                            cached.status, cached.body, stale = true
                        )
                    }
                    // Negative caching: a missing release/screenshot
                    // folder is not re-asked for the negative TTL.
                    writeCache(url, CacheEntry(null, now, 404, null))
                    return ApiResponse(404, null, stale = false)
                }
                code == 403 || code == 429 -> {
                    if (cached != null) {
                        return ApiResponse(
                            cached.status, cached.body, stale = true
                        )
                    }
                    throw rateLimitException(search)
                }
                code == 401 -> {
                    if (cached != null) {
                        return ApiResponse(
                            cached.status, cached.body, stale = true
                        )
                    }
                    throw LocalizedException(R.string.github_token_invalid)
                }
                else -> {
                    if (cached != null) {
                        return ApiResponse(
                            cached.status, cached.body, stale = true
                        )
                    }
                    throw LocalizedException(R.string.error_github_http, code)
                }
            }
        } catch (e: IOException) {
            if (cached != null) {
                return ApiResponse(cached.status, cached.body, stale = true)
            }
            throw LocalizedException(R.string.error_network)
        } finally {
            conn.disconnect()
        }
    }

    /**
     * Current core budget from /rate_limit. That endpoint does not
     * count against the limit, so the settings screen can refresh
     * the indicator (and validate a freshly saved token) for free.
     * Throws [LocalizedException] when the saved token is rejected.
     */
    fun fetchRateLimit(): RateInfo? {
        val conn = openConnection("https://api.github.com/rate_limit")
        try {
            val code = conn.responseCode
            recordRateHeaders(conn, search = false)
            if (code == 401) {
                throw LocalizedException(R.string.github_token_invalid)
            }
            if (code !in 200..299) return rateInfo()
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val core = JSONObject(body)
                .optJSONObject("resources")?.optJSONObject("core")
                ?: return rateInfo()
            val limit = core.optInt("limit", -1)
            val remaining = core.optInt("remaining", -1)
            val reset = core.optLong("reset", 0L)
            if (limit < 0 || remaining < 0) return rateInfo()
            synchronized(rateLock) {
                coreLimit = limit
                coreRemaining = remaining
                coreResetEpochSec = reset
            }
            appContext?.let {
                SettingsStore.saveRateInfo(it, limit, remaining, reset)
            }
            return RateInfo(limit, remaining, reset)
        } catch (e: IOException) {
            return rateInfo()
        } finally {
            conn.disconnect()
        }
    }

    // ---------------------------------------------------------------
    // Endpoints
    // ---------------------------------------------------------------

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

    /**
     * Fetches the latest release and picks the best APK asset.
     * Network: call on IO. Served from the disk cache while fresh;
     * [forceRefresh] (manual update check) revalidates with the
     * ETag. When the limit is exhausted the saved copy is returned
     * with [ReleaseInfo.stale] set instead of throwing.
     */
    fun fetchLatestRelease(
        owner: String,
        repo: String,
        forceRefresh: Boolean = false
    ): ReleaseInfo {
        // Without a token the API budget is only 60/hour, so use
        // github.com web pages instead (not on the API meter):
        // releases/latest redirects to the newest tag, and
        // expanded_assets lists its files. With a token the API
        // answer is richer, so keep using it.
        var webError: LocalizedException? = null
        if (!hasToken()) {
            try {
                return fetchLatestReleaseWeb(owner, repo, forceRefresh)
            } catch (e: LocalizedException) {
                // Only "no release at all" is definitive from the
                // web path. A parser miss (no_apk/no_files) or a
                // hiccup falls through to the API, which may still
                // answer; the web error is kept in case the API
                // cannot (rate limit / network).
                if (e.messageRes == R.string.error_no_release) throw e
                webError = e
            }
        }
        val response = try {
            get(
                "https://api.github.com/repos/${seg(owner)}/${seg(repo)}/releases/latest",
                TTL_RELEASE,
                forceRefresh
            )
        } catch (e: LocalizedException) {
            throw if (isRateLimitFailure(e)) e else webError ?: e
        }
        if (response.status == 404 || response.body == null) {
            throw LocalizedException(R.string.error_no_release)
        }
        val json = JSONObject(response.body)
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
            downloadUrl = apk.third,
            stale = response.stale
        )
    }


    private fun hasToken(): Boolean =
        !appContext?.let { SettingsStore.loadGitHubToken(it) }.isNullOrBlank()

    /**
     * Latest release via github.com web pages, no API quota used.
     * Notes/date come from the releases Atom feed when available.
     */
    private fun fetchLatestReleaseWeb(
        owner: String,
        repo: String,
        forceRefresh: Boolean
    ): ReleaseInfo {
        // 1) Newest tag from the redirect, without following it.
        // The resolved tag is cached like any other response:
        // while fresh no request is made at all, and when the
        // network is down the last known tag is served stale so
        // the cached asset list below can still be shown offline
        // (stale-if-error, same as the API path).
        val tagCacheKey =
            "rave://latest-tag/${seg(owner)}/${seg(repo)}"
        val cachedTag = readCache(tagCacheKey)
            ?.takeIf { it.status in 200..299 && !it.body.isNullOrBlank() }
        var tagStale = false
        val tag = if (cachedTag != null && !forceRefresh &&
            System.currentTimeMillis() - cachedTag.fetchedAt < TTL_RELEASE
        ) {
            cachedTag.body!!
        } else {
            val conn = URL(
                "https://github.com/${seg(owner)}/${seg(repo)}/releases/latest"
            ).openConnection() as HttpURLConnection
            conn.instanceFollowRedirects = false
            conn.connectTimeout = 15_000
            conn.readTimeout = 15_000
            conn.setRequestProperty("User-Agent", USER_AGENT)
            try {
                val code = conn.responseCode
                val location = conn.getHeaderField("Location") ?: ""
                when {
                    code == 404 ->
                        throw LocalizedException(R.string.error_no_release)
                    code in 300..399 && "/releases/tag/" in location ->
                        location.substringAfter("/releases/tag/")
                            .substringBefore('?').substringBefore('#')
                            .let { java.net.URLDecoder.decode(it, "UTF-8") }
                            .also { resolved ->
                                if (resolved.isNotBlank()) {
                                    writeCache(
                                        tagCacheKey,
                                        CacheEntry(
                                            null,
                                            System.currentTimeMillis(),
                                            200,
                                            resolved
                                        )
                                    )
                                }
                            }
                    cachedTag != null -> {
                        tagStale = true
                        cachedTag.body!!
                    }
                    else -> throw LocalizedException(R.string.error_network)
                }
            } catch (e: IOException) {
                if (cachedTag != null) {
                    tagStale = true
                    cachedTag.body!!
                } else {
                    throw LocalizedException(R.string.error_network)
                }
            } finally {
                conn.disconnect()
            }
        }
        if (tag.isBlank()) throw LocalizedException(R.string.error_no_release)

        // 2) File list from expanded_assets (cached like API calls).
        val encodedTag = seg(tag).replace("+", "%20")
        val assetsResponse = get(
            "https://github.com/${seg(owner)}/${seg(repo)}/releases/expanded_assets/$encodedTag",
            TTL_RELEASE,
            forceRefresh,
            web = true,
            // A 404 here may just mean the release was published
            // moments ago; re-ask soon instead of hiding it 1h.
            negativeTtlMillis = 5L * 60 * 1000
        )
        val html = assetsResponse.body
            ?: throw LocalizedException(R.string.error_no_files)
        val candidates = mutableListOf<Triple<String, Long, String>>()
        val linkRegex = Regex(
            """href="(/[^"]+/releases/download/[^"]+\.(?:apk|apkm|xapk|apks))"""",
            RegexOption.IGNORE_CASE
        )
        for (match in linkRegex.findAll(html)) {
            val path = match.groupValues[1]
            val name = java.net.URLDecoder.decode(
                path.substringAfterLast('/'), "UTF-8"
            )
            // Size text follows the link in the same row.
            val size = assetSizeAfter(html, match.range.last)
            candidates.add(Triple(name, size, "https://github.com$path"))
        }
        if (candidates.isEmpty()) {
            throw LocalizedException(R.string.error_no_apk)
        }
        val apk = pickApkFrom(candidates)
            ?: throw LocalizedException(R.string.error_no_apk)

        // 3) Notes + date from the Atom feed (best effort).
        var notes = ""
        var publishedAt = ""
        var name = tag
        try {
            val feed = get(
                "https://github.com/${seg(owner)}/${seg(repo)}/releases.atom",
                TTL_RELEASE,
                forceRefresh,
                web = true
            ).body
            if (feed != null) {
                val entry = Regex("<entry>(.*?)</entry>", RegexOption.DOT_MATCHES_ALL)
                    .findAll(feed)
                    .firstOrNull { "/releases/tag/$encodedTag\"" in it.value || "/releases/tag/$encodedTag<" in it.value || "/releases/tag/$tag\"" in it.value || "/releases/tag/$tag<" in it.value }
                if (entry != null) {
                    val e = entry.value
                    Regex("<title>(.*?)</title>", RegexOption.DOT_MATCHES_ALL)
                        .find(e)?.groupValues?.get(1)?.let { name = unescapeHtml(it.trim()) }
                    Regex("<updated>(.*?)</updated>")
                        .find(e)?.groupValues?.get(1)?.let { publishedAt = it.trim() }
                    Regex("<content[^>]*>(.*?)</content>", RegexOption.DOT_MATCHES_ALL)
                        .find(e)?.groupValues?.get(1)?.let {
                            notes = unescapeHtml(it)
                                .replace(Regex("<br\\s*/?>"), "\n")
                                .replace(Regex("</p>"), "\n\n")
                                .replace(Regex("<[^>]+>"), "")
                                .trim()
                        }
                }
            }
        } catch (e: Exception) {
            // Notes are optional; the download still works.
        }
        return ReleaseInfo(
            tag = tag,
            name = name,
            publishedAt = publishedAt,
            notes = notes,
            apkName = apk.first,
            apkSizeBytes = apk.second,
            downloadUrl = apk.third,
            stale = assetsResponse.stale || tagStale
        )
    }

    /**
     * APK size printed after a download link in expanded_assets.
     * The scan stops at the next link, so an asset whose size is
     * missing or rendered differently can never steal the next
     * asset's size. Returns 0 when no size is found in the row.
     */
    internal fun assetSizeAfter(html: String, fromIndex: Int): Long {
        var end = minOf(html.length, fromIndex + 2000)
        val nextLink = html.indexOf("<a ", fromIndex + 1)
        if (nextLink in (fromIndex + 1) until end) end = nextLink
        if (fromIndex >= end) return 0L
        val sizeMatch = Regex(
            """>([0-9][0-9,]*(?:\.[0-9]+)?)\s*(B|KB|MB|GB|KiB|MiB|GiB)<"""
        ).find(html.substring(fromIndex, end)) ?: return 0L
        val value = sizeMatch.groupValues[1]
            .replace(",", "").toDoubleOrNull() ?: return 0L
        val mult = when (sizeMatch.groupValues[2]) {
            "GB", "GiB" -> 1024.0 * 1024 * 1024
            "MB", "MiB" -> 1024.0 * 1024
            "KB", "KiB" -> 1024.0
            else -> 1.0
        }
        return (value * mult).toLong()
    }

    private fun unescapeHtml(text: String): String = text
        .replace("&lt;", "<").replace("&gt;", ">")
        .replace("&quot;", "\"").replace("&#39;", "'")
        .replace("&amp;", "&")

    /**
     * Recent releases for the version picker, newest first. Versions
     * without an installable APK are included with a null release so
     * the picker can show them as unavailable. Network: call on IO.
     */
    fun fetchReleases(owner: String, repo: String): List<ReleaseOption> {
        val response = get(
            "https://api.github.com/repos/${seg(owner)}/${seg(repo)}/releases?per_page=30",
            TTL_RELEASES
        )
        if (response.status == 404 || response.body == null) {
            throw LocalizedException(R.string.error_no_release)
        }
        val array = org.json.JSONArray(response.body)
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
                            downloadUrl = it.third,
                            stale = response.stale
                        )
                    }
                )
            )
        }
        return options
    }

    /** Stars/forks/license/dates for the detail page. Null on failure. */
    fun fetchRepoInfo(owner: String, repo: String): RepoInfo? {
        val response = try {
            get("https://api.github.com/repos/${seg(owner)}/${seg(repo)}", TTL_REPO_INFO)
        } catch (e: Exception) {
            return null
        }
        val body = response.body ?: return null
        return try {
            val json = JSONObject(body)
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

    /**
     * All phone screenshots from the repo's fastlane metadata, if
     * any. Tries the common layouts; returns an empty list when
     * there are none (the detail page then hides the section).
     * Every image in the folder is returned, in natural file-name
     * order (1, 2, … 10), not just the first few. Listings (and
     * their 404s) are cached for a week.
     */
    fun fetchScreenshots(owner: String, repo: String): List<String> {
        val dirs = listOf(
            "fastlane/metadata/android/en-US/images/phoneScreenshots",
            "fastlane/metadata/en-US/images/phoneScreenshots",
            "metadata/en-US/images/phoneScreenshots"
        )
        for (dir in dirs) {
            val response = try {
                get(
                    "https://api.github.com/repos/${seg(owner)}/${seg(repo)}/contents/${dir.split('/').joinToString("/") { seg(it) }}",
                    TTL_SCREENSHOTS
                )
            } catch (e: Exception) {
                continue
            }
            val body = response.body ?: continue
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
                        // Some repos (e.g. Obtainium) keep the real
                        // images elsewhere and symlink them into
                        // fastlane; the download URL then returns the
                        // link target as text, not an image. Resolve
                        // the target path against this folder.
                        val target = item.optString("target")
                        val url = if (item.optString("type") == "symlink" &&
                            target.isNotBlank()
                        ) {
                            val parts = (dir.split('/') +
                                target.split('/')).toMutableList()
                            val resolved = mutableListOf<String>()
                            for (part in parts) {
                                when (part) {
                                    "", "." -> Unit
                                    ".." -> if (resolved.isNotEmpty()) {
                                        resolved.removeAt(resolved.lastIndex)
                                    }
                                    else -> resolved.add(part)
                                }
                            }
                            "https://raw.githubusercontent.com/" +
                                "${seg(owner)}/${seg(repo)}/HEAD/" +
                                resolved.joinToString("/")
                        } else {
                            item.optString("download_url")
                        }
                        url.takeIf { it.isNotBlank() }
                            ?.let { named.add(name to it) }
                    }
                }
                if (named.isNotEmpty()) {
                    return named
                        .sortedWith(compareBy(naturalOrder) { it.first })
                        .map { it.second }
                        .distinct()
                }
            } catch (e: Exception) {
                // Try the next layout.
            }
        }
        return emptyList()
    }

    /**
     * APK choice: debug builds are skipped; arm64-v8a > universal >
     * no-ABI > the rest. Split bundles are a fallback only. Returns (file name, size, download URL).
     */
    private fun pickApk(assets: org.json.JSONArray): Triple<String, Long, String>? {
        val candidates = mutableListOf<Triple<String, Long, String>>()
        for (i in 0 until assets.length()) {
            val a = assets.getJSONObject(i)
            candidates.add(
                Triple(
                    a.optString("name"),
                    a.optLong("size"),
                    a.optString("browser_download_url")
                )
            )
        }
        return pickApkFrom(candidates)
    }

    private fun pickApkFrom(
        assets: List<Triple<String, Long, String>>
    ): Triple<String, Long, String>? {
        fun score(name: String): Int {
            val lower = name.lowercase()
            return when {
                "arm64" in lower -> 100
                "universal" in lower -> 90
                "armeabi" in lower || "x86" in lower -> 10
                else -> 50
            }
        }
        val usable = assets.filter {
            "debug" !in it.first.lowercase()
        }
        // A single APK is always preferred; a split bundle
        // (.apkm/.xapk/.apks) is only picked when the release has
        // no suitable single APK.
        return usable
            .filter { it.first.lowercase().endsWith(".apk") }
            .maxByOrNull { score(it.first) }
            ?: usable
                .filter { ApkSafety.isBundle(it.first) }
                .maxByOrNull { score(it.first) }
    }

    /**
     * Searches GitHub for Android-app repositories matching [query],
     * most-starred first. The first page tries `topic:android` (repos
     * that tag themselves as Android apps); when that finds almost
     * nothing, it retries with a broader name/description search so
     * untagged apps still show up. Later pages reuse the query that
     * worked ([effectiveQuery] from the previous page).
     *
     * The unauthenticated search limit is 10 requests/minute (30
     * with a token); results are cached for a few minutes so
     * retyping the same query is free. Network: call on IO.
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
        val response = get(
            "https://api.github.com/search/repositories" +
                "?q=$encoded&sort=stars&order=desc&per_page=30&page=$page",
            TTL_SEARCH,
            search = true
        )
        val body = response.body
            ?: throw LocalizedException(R.string.error_search_rate_limit)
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
    }
}
