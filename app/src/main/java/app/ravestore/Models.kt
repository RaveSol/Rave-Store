package app.ravestore

import android.content.Context
import androidx.annotation.StringRes

/** A catalog app. If packageName is empty, installed checks are skipped. */
data class CatalogApp(
    val name: String,
    val owner: String,
    val repo: String,
    val category: String,
    /** Turkish description from the bundled catalog. */
    val description: String,
    /** English description; shown for every UI language except Turkish. */
    val descriptionEn: String = "",
    val packageName: String = "",
    val iconUrl: String = "",
    val featured: Boolean = false,
    val popular: Boolean = false
) {
    val id: String get() = "$owner/$repo"
    val repoUrl: String get() = "https://github.com/$owner/$repo"

    /**
     * Description for the given UI language tag. Empty means the app was
     * added by the user and the UI should show a generic line instead.
     */
    fun localizedDescription(languageTag: String): String =
        if (languageTag == "tr") description else descriptionEn.ifBlank { description }
}

/** Latest GitHub release info plus the chosen APK asset. */
data class ReleaseInfo(
    val tag: String,
    val name: String,
    val publishedAt: String,
    val notes: String,
    val apkName: String,
    val apkSizeBytes: Long,
    val downloadUrl: String,
    /**
     * True when this copy came from the saved cache because GitHub
     * could not be re-asked (rate limit or no connection). The UI
     * shows a calm "saved data" note instead of an error.
     */
    val stale: Boolean = false
)

/**
 * One entry in the version picker. [release] is null when that
 * version has no installable APK asset, so it cannot be picked.
 */
data class ReleaseOption(
    val tag: String,
    val name: String,
    val publishedAt: String,
    val prerelease: Boolean,
    val release: ReleaseInfo?
)

/** Public repo facts shown on the detail page. */
data class RepoInfo(
    val stars: Int,
    val forks: Int,
    val license: String,
    val createdAt: String,
    val pushedAt: String
)

/**
 * An error whose message is a string resource, so it can be shown in the
 * user's language wherever it surfaces (UI, popup, notification). The
 * networking code throws these instead of hardcoded text.
 */
class LocalizedException(
    @StringRes val messageRes: Int,
    vararg val args: Any
) : Exception() {
    fun localizedMessage(context: Context): String =
        LocaleHelper.wrap(context).getString(messageRes, *args)
}

/** User-facing message for any failure, in the chosen language. */
fun Throwable.localizedMessage(context: Context): String =
    if (this is LocalizedException) {
        localizedMessage(context)
    } else {
        LocaleHelper.wrap(context).getString(R.string.unknown_error)
    }

/** One repository from the GitHub search API. */
data class GitHubRepoResult(
    val owner: String,
    val repo: String,
    val description: String,
    val stars: Int,
    val language: String,
    val avatarUrl: String
) {
    val id: String get() = "$owner/$repo"

    /**
     * The same repo as a catalog app, so the existing detail page
     * (install, favorite, track) works for search results too.
     * Package name is unknown, so installed checks are skipped.
     */
    fun toCatalogApp(): CatalogApp = CatalogApp(
        name = repo,
        owner = owner,
        repo = repo,
        category = "Diğer",
        description = description,
        descriptionEn = description,
        packageName = "",
        iconUrl = avatarUrl
    )
}

/** A page of GitHub search results. */
data class GitHubSearchPage(
    val results: List<GitHubRepoResult>,
    val totalCount: Int,
    /** The query that actually produced these results (for paging). */
    val effectiveQuery: String,
    val page: Int
) {
    val hasMore: Boolean get() = page * 30 < totalCount.coerceAtMost(1000)
}
