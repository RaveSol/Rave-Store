package app.ravestore

/** Katalogdaki bir uygulama. packageName boşsa kurulu kontrolü yapılamaz. */
data class CatalogApp(
    val name: String,
    val owner: String,
    val repo: String,
    val category: String,
    val description: String,
    val packageName: String = "",
    val iconUrl: String = "",
    val featured: Boolean = false,
    val popular: Boolean = false
) {
    val id: String get() = "$owner/$repo"
    val repoUrl: String get() = "https://github.com/$owner/$repo"
}

/** GitHub son release bilgisi + seçilen APK asset'i. */
data class ReleaseInfo(
    val tag: String,
    val name: String,
    val publishedAt: String,
    val notes: String,
    val apkName: String,
    val apkSizeBytes: Long,
    val downloadUrl: String
)
