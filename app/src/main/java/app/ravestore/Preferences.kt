package app.ravestore

import android.content.Context
import android.content.res.Configuration
import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import java.util.Locale

/** Accent color options. The default is the light blue from the Rave theme. */
enum class AccentOption(
    @StringRes val labelRes: Int,
    val color: Color,
    val onColor: Color
) {
    MAVI(R.string.accent_blue, Color(0xFF6EC6FF), Color(0xFF06283D)),
    MOR(R.string.accent_purple, Color(0xFFB388FF), Color(0xFF2A1450)),
    YESIL(R.string.accent_green, Color(0xFF7BE495), Color(0xFF0B3318)),
    TURUNCU(R.string.accent_orange, Color(0xFFFFB26B), Color(0xFF4A2600)),
    PEMBE(R.string.accent_pink, Color(0xFFFF8FAB), Color(0xFF4A1020))
}

data class UserSettings(
    val onboardingDone: Boolean = false,
    /** BCP-47 language tag chosen by the user; null = not chosen yet. */
    val language: String? = null,
    val darkTheme: Boolean = true,
    val accent: AccentOption = AccentOption.MAVI,
    val interestCategories: Set<String> = emptySet(),
    val updateCheckEnabled: Boolean = true
)

/**
 * User preferences (language, theme, accent, interest categories, update
 * checks). The first-run setup is shown once via the flag below; users
 * upgrading from v0.2 do not have the flag, so they see it too.
 */
object SettingsStore {
    private const val PREFS = "rave_store"
    private const val KEY_ONBOARDING = "onboarding_done_v3"
    private const val KEY_LANGUAGE = "language"
    private const val KEY_DARK = "dark_theme"
    private const val KEY_ACCENT = "accent"
    private const val KEY_INTERESTS = "interest_categories"
    private const val KEY_UPDATE_CHECK = "update_check_enabled"

    fun load(context: Context): UserSettings {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val accent = try {
            AccentOption.valueOf(prefs.getString(KEY_ACCENT, null) ?: AccentOption.MAVI.name)
        } catch (e: IllegalArgumentException) {
            AccentOption.MAVI
        }
        return UserSettings(
            onboardingDone = prefs.getBoolean(KEY_ONBOARDING, false),
            language = prefs.getString(KEY_LANGUAGE, null),
            darkTheme = prefs.getBoolean(KEY_DARK, true),
            accent = accent,
            interestCategories = prefs.getStringSet(KEY_INTERESTS, emptySet()) ?: emptySet(),
            updateCheckEnabled = prefs.getBoolean(KEY_UPDATE_CHECK, true)
        )
    }

    fun save(context: Context, settings: UserSettings) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_ONBOARDING, settings.onboardingDone)
            .putString(KEY_LANGUAGE, settings.language)
            .putBoolean(KEY_DARK, settings.darkTheme)
            .putString(KEY_ACCENT, settings.accent.name)
            .putStringSet(KEY_INTERESTS, settings.interestCategories)
            .putBoolean(KEY_UPDATE_CHECK, settings.updateCheckEnabled)
            .apply()
    }
}

/** A supported UI language; [nativeName] is shown as-is in the picker. */
data class LanguageOption(val tag: String, val nativeName: String)

/**
 * UI language handling with the standard Android resource system:
 * strings live in values/ (English) and values-<lang>/ folders.
 *
 * The chosen language is stored in preferences and applied by wrapping
 * the base context in MainActivity.attachBaseContext; changing it saves
 * the choice and recreates the activity. This avoids an AppCompat
 * dependency (the app uses ComponentActivity, not AppCompatActivity).
 * Until the user picks one, the device language is used when supported,
 * otherwise English.
 */
object LocaleHelper {

    val supported: List<LanguageOption> = listOf(
        LanguageOption("en", "English"),
        LanguageOption("tr", "Türkçe"),
        LanguageOption("es", "Español"),
        LanguageOption("de", "Deutsch"),
        LanguageOption("fr", "Français"),
        LanguageOption("pt", "Português"),
        LanguageOption("ru", "Русский"),
        LanguageOption("ar", "العربية"),
        LanguageOption("hi", "हिन्दी"),
        LanguageOption("id", "Bahasa Indonesia")
    )

    private val supportedTags = supported.map { it.tag }.toSet()

    /**
     * The language to actually display: the user's choice, else the
     * device language if supported, else English.
     */
    fun resolveTag(context: Context): String {
        val chosen = SettingsStore.load(context).language
        if (chosen != null && chosen in supportedTags) return chosen
        val device = context.resources.configuration.locales[0].language
        return if (device in supportedTags) device else "en"
    }

    /**
     * Returns a context whose resources use the resolved language.
     * Used for the activity base context and for notifications, which
     * are built from a service context that has no locale wrapping.
     */
    fun wrap(context: Context): Context {
        val locale = Locale.forLanguageTag(resolveTag(context))
        Locale.setDefault(locale)
        val config = Configuration(context.resources.configuration)
        config.setLocale(locale)
        config.setLayoutDirection(locale)
        return context.createConfigurationContext(config)
    }
}
