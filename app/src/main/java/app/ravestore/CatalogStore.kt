package app.ravestore

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/**
 * Katalog kaynağı: şimdilik assets/catalog.json (gömülü).
 * İleride aynı JSON uzaktan (örn. repo'daki raw katalog) çekilecek;
 * format aynı kalacağı için burası tek değişecek yer.
 * Kullanıcının link ile eklediği repolar SharedPreferences'ta saklanır.
 */
object CatalogStore {
    private const val PREFS = "rave_store"
    private const val KEY_CUSTOM = "custom_apps_json"

    fun loadBundled(context: Context): List<CatalogApp> {
        val text = context.assets.open("catalog.json").bufferedReader().use { it.readText() }
        val apps = JSONObject(text).getJSONArray("apps")
        return parseApps(apps)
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
        updated.forEach { a ->
            array.put(
                JSONObject()
                    .put("name", a.name)
                    .put("owner", a.owner)
                    .put("repo", a.repo)
                    .put("category", a.category)
                    .put("description", a.description)
                    .put("packageName", a.packageName)
                    .put("iconUrl", a.iconUrl)
                    .put("featured", a.featured)
                    .put("popular", a.popular)
            )
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_CUSTOM, array.toString())
            .apply()
    }

    /** Gömülü katalog + kullanıcının ekledikleri (aynı repo iki kez çıkmaz). */
    fun loadAll(context: Context): List<CatalogApp> {
        val bundled = loadBundled(context)
        val bundledIds = bundled.map { it.id.lowercase() }.toSet()
        val custom = loadCustom(context).filterNot { it.id.lowercase() in bundledIds }
        return bundled + custom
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
                    description = o.optString("description"),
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
     * "owner/repo", "github.com/owner/repo" veya tam URL kabul eder.
     * Geçersizse null döner.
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
