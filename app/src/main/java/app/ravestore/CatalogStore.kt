package app.ravestore

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/**
 * Catalog source: assets/catalog.json for now (bundled). If the same
 * JSON is fetched remotely later, this is the only place that changes.
 * Repos the user adds by link are stored in SharedPreferences.
 */
object CatalogStore {
    private const val PREFS = "rave_store"
    private const val KEY_CUSTOM = "custom_apps_json"

    // Process-wide cache: the bundled JSON is read and parsed once,
    // not on every activity recreate (language change) or tab switch.
    @Volatile
    private var bundledCache: List<CatalogApp>? = null

    @Volatile
    private var allCache: List<CatalogApp>? = null

    /** The cached full catalog, or null if it was never loaded. */
    fun cachedAll(): List<CatalogApp>? = allCache

    private fun invalidateAll() {
        allCache = null
    }

    fun loadBundled(context: Context): List<CatalogApp> {
        bundledCache?.let { return it }
        val text = context.assets.open("catalog.json").bufferedReader().use { it.readText() }
        val apps = JSONObject(text).getJSONArray("apps")
        return parseApps(apps).also { bundledCache = it }
    }

    fun loadCustom(context: Context): List<CatalogApp> {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_CUSTOM, null) ?: return emptyList()
        return try {
            parseApps(JSONArray(raw))
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun addCustom(context: Context, app: CatalogApp) {
        val current = loadCustom(context).filterNot { it.id.equals(app.id, ignoreCase = true) }
        val updated = current + app
        val array = JSONArray()
        updated.forEach { a -> array.put(appToJson(a)) }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_CUSTOM, array.toString())
            .apply()
        invalidateAll()
    }

    /** Removes every user-added repo. */
    fun clearCustom(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().remove(KEY_CUSTOM).apply()
        invalidateAll()
    }

    private fun appToJson(a: CatalogApp): JSONObject =
        JSONObject()
            .put("name", a.name)
            .put("owner", a.owner)
            .put("repo", a.repo)
            .put("category", a.category)
            .put("description", a.description)
            .put("descriptionEn", a.descriptionEn)
            .put("packageName", a.packageName)
            .put("iconUrl", a.iconUrl)
            .put("featured", a.featured)
            .put("popular", a.popular)

    /**
     * Portable JSON of the user's added repos + favorites, for the
     * export/import in Settings (clipboard based, no file picker).
     */
    fun exportJson(context: Context, favorites: Set<String>): String {
        val custom = JSONArray()
        loadCustom(context).forEach { custom.put(appToJson(it)) }
        return JSONObject()
            .put("app", "rave-store")
            .put("version", 1)
            .put("customApps", custom)
            .put("favorites", JSONArray(favorites.toList()))
            .toString(2)
    }

    /**
     * Applies an export produced by [exportJson]. Returns the imported
     * favorite ids, or null when the text is not a valid export.
     */
    fun importJson(context: Context, text: String): Set<String>? {
        return try {
            if (text.length > 500_000) return null
            val root = JSONObject(text.trim())
            if (root.optString("app") != "rave-store" || root.optInt("version") != 1) return null
            val custom = root.optJSONArray("customApps") ?: JSONArray()
            parseApps(custom).take(500)
                .filter { parseRepoInput(it.id) == it.owner to it.repo }
                .forEach { app ->
                    val safe = listOf(
                        "https://raw.githubusercontent.com/",
                        "https://avatars.githubusercontent.com/"
                    ).any { app.iconUrl.startsWith(it) }
                    addCustom(context, if (safe) app else app.copy(iconUrl = ""))
                }
            val favorites = root.optJSONArray("favorites") ?: JSONArray()
            val ids = mutableSetOf<String>()
            for (i in 0 until favorites.length()) {
                favorites.optString(i).takeIf { it.isNotBlank() }?.let { ids.add(it) }
            }
            ids
        } catch (e: Exception) {
            null
        }
    }

    /** Bundled catalog + user additions (a repo never appears twice). */
    fun loadAll(context: Context): List<CatalogApp> {
        allCache?.let { return it }
        val bundled = loadBundled(context)
        val bundledIds = bundled.map { it.id.lowercase() }.toSet()
        val custom = loadCustom(context).filterNot { it.id.lowercase() in bundledIds }
        return (bundled + custom).also { allCache = it }
    }

    private fun parseApps(array: JSONArray): List<CatalogApp> {
        val result = mutableListOf<CatalogApp>()
        for (i in 0 until array.length()) {
            val o = array.getJSONObject(i)
            result.add(
                CatalogApp(
                    name = o.optString("name"),
                    owner = o.optString("owner"),
                    repo = o.optString("repo"),
                    category = o.optString("category", "Diğer"),
                    // Older versions stored a Turkish placeholder as the
                    // description of user-added repos; treat it as empty
                    // so the UI shows a localized generic line instead.
                    description = o.optString("description")
                        .takeUnless { it == "Senin eklediğin repo." } ?: "",
                    descriptionEn = o.optString("descriptionEn"),
                    packageName = o.optString("packageName"),
                    iconUrl = o.optString("iconUrl"),
                    featured = o.optBoolean("featured", false),
                    popular = o.optBoolean("popular", false)
                )
            )
        }
        return result
    }

    /**
     * Accepts "owner/repo", "github.com/owner/repo" or a full URL.
     * Returns null when invalid.
     */
    fun parseRepoInput(input: String): Pair<String, String>? {
        var s = input.trim()
        if (s.isEmpty()) return null
        s = s.removePrefix("https://").removePrefix("http://")
        s = s.removePrefix("www.").removePrefix("github.com/")
        s = s.removeSuffix(".git").trim('/')
        val parts = s.split('/').filter { it.isNotBlank() }
        if (parts.size < 2) return null
        val owner = parts[0]
        val repo = parts[1]
        val valid = Regex("^[A-Za-z0-9_.-]+$")
        if (!valid.matches(owner) || !valid.matches(repo)) return null
        return owner to repo
    }
}
