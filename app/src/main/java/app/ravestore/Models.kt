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
    val downloadUrl: String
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
