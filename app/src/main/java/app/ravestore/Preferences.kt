package app.ravestore

import android.content.Context
import android.content.res.Configuration
import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import java.util.Locale

/** Accent color options. The default is a neutral graphite grey. */
enum class AccentOption(
    @StringRes val labelRes: Int,
    val color: Color,
    val onColor: Color
) {
    GRI(R.string.accent_grey, Color(0xFFC9CED6), Color(0xFF1A1C20)),
    MAVI(R.string.accent_blue, Color(0xFF6EC6FF), Color(0xFF06283D)),
    MOR(R.string.accent_purple, Color(0xFFB388FF), Color(0xFF2A1450)),
    YESIL(R.string.accent_green, Color(0xFF7BE495), Color(0xFF0B3318)),
    TURUNCU(R.string.accent_orange, Color(0xFFFFB26B), Color(0xFF4A2600)),
    PEMBE(R.string.accent_pink, Color(0xFFFF8FAB), Color(0xFF4A1020)),
    KIRMIZI(R.string.accent_red, Color(0xFFFF6B6B), Color(0xFF4A0E0E)),
    TURKUAZ(R.string.accent_teal, Color(0xFF4FE3C1), Color(0xFF06382C)),
    SARI(R.string.accent_yellow, Color(0xFFFFD93D), Color(0xFF4A3800)),
    INDIGO(R.string.accent_indigo, Color(0xFF8B9DFF), Color(0xFF16205C))
}

/** Full app theme presets; LIGHT is the only light one. */
enum class ThemePreset(@StringRes val labelRes: Int, val isDark: Boolean) {
    AMOLED(R.string.theme_amoled, true),
    GRAPHITE(R.string.theme_graphite, true),
    MIDNIGHT(R.string.theme_midnight, true),
    DEEP_PURPLE(R.string.theme_deep_purple, true),
    FOREST(R.string.theme_forest, true),
    LIGHT(R.string.theme_light, false)
}

data class UserSettings(
    val onboardingDone: Boolean = false,
    /** BCP-47 language tag chosen by the user; null = not chosen yet. */
    val language: String? = null,
    val darkTheme: Boolean = true,
    val themePreset: ThemePreset = ThemePreset.AMOLED,
    val accent: AccentOption = AccentOption.GRI,
    val interestCategories: Set<String> = emptySet(),
    val updateCheckEnabled: Boolean = true,
    /** Favorite app ids ("owner/repo"). */
    val favorites: Set<String> = emptySet(),
    val updateFrequency: UpdateFrequency = UpdateFrequency.STARTUP,
    /** Epoch millis of the last automatic update check; 0 = never. */
    val lastUpdateCheckAt: Long = 0L,
    /** Soft UI sound effects (tap, tab, scroll, favorite, done). */
    val soundEnabled: Boolean = true,
    /** Slowly drifting dot field behind the dark theme. */
    val animatedBackground: Boolean = true
)

/** How often installed apps are checked for updates automatically. */
enum class UpdateFrequency { STARTUP, DAILY, OFF }

/**
 * User preferences (language, theme, accent, interest categories, update
 * checks). The first-run setup is shown once via the flag below; users
 * upgrading from v0.2 do not have the flag, so they see it too.
 */
object SettingsStore {
    private const val PREFS = "rave_store"
    private const val SECRET_PREFS = "rave_secret"
    private const val KEY_ONBOARDING = "onboarding_done_v3"
    private const val KEY_LANGUAGE = "language"
    private const val KEY_DARK = "dark_theme"
    private const val KEY_THEME_PRESET = "theme_preset"
    private const val KEY_ACCENT = "accent"
    private const val KEY_INTERESTS = "interest_categories"
    private const val KEY_UPDATE_CHECK = "update_check_enabled"
    private const val KEY_FAVORITES = "favorites"
    private const val KEY_UPDATE_FREQUENCY = "update_frequency"
    private const val KEY_LAST_UPDATE_CHECK = "last_update_check_at"
    private const val KEY_SOUND = "sound_enabled"
    private const val KEY_ANIMATED_BG = "animated_background"
    private const val KEY_LAST_SEEN_VERSION = "last_seen_version_code"
    private const val KEY_GITHUB_TOKEN = "github_token"
    private const val KEY_RATE_LIMIT = "rate_limit"
    private const val KEY_RATE_REMAINING = "rate_remaining"
    private const val KEY_RATE_RESET = "rate_reset"

    fun load(context: Context): UserSettings {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val accent = try {
            AccentOption.valueOf(prefs.getString(KEY_ACCENT, null) ?: AccentOption.GRI.name)
        } catch (e: IllegalArgumentException) {
            AccentOption.GRI
        }
        val dark = prefs.getBoolean(KEY_DARK, true)
        val preset = try {
            ThemePreset.valueOf(
                prefs.getString(KEY_THEME_PRESET, null)
                    ?: if (dark) ThemePreset.AMOLED.name else ThemePreset.LIGHT.name
            )
        } catch (e: IllegalArgumentException) {
            if (dark) ThemePreset.AMOLED else ThemePreset.LIGHT
        }
        return UserSettings(
            onboardingDone = prefs.getBoolean(KEY_ONBOARDING, false),
            language = prefs.getString(KEY_LANGUAGE, null),
            darkTheme = preset.isDark,
            themePreset = preset,
            accent = accent,
            interestCategories = prefs.getStringSet(KEY_INTERESTS, emptySet()) ?: emptySet(),
            updateCheckEnabled = prefs.getBoolean(KEY_UPDATE_CHECK, true),
            favorites = prefs.getStringSet(KEY_FAVORITES, emptySet()) ?: emptySet(),
            updateFrequency = try {
                UpdateFrequency.valueOf(
                    prefs.getString(KEY_UPDATE_FREQUENCY, null)
                        ?: if (prefs.getBoolean(KEY_UPDATE_CHECK, true)) {
                            UpdateFrequency.STARTUP.name
                        } else {
                            UpdateFrequency.OFF.name
                        }
                )
            } catch (e: IllegalArgumentException) {
                UpdateFrequency.STARTUP
            },
            lastUpdateCheckAt = prefs.getLong(KEY_LAST_UPDATE_CHECK, 0L),
            soundEnabled = prefs.getBoolean(KEY_SOUND, true),
            animatedBackground = prefs.getBoolean(KEY_ANIMATED_BG, true)
        )
    }

    /**
     * Records the last automatic update check only. Used instead of a
     * full settings save so finishing a check does not recompose the
     * whole UI.
     */
    /** Version code whose What's New notes the user already saw; 0 = never. */
    fun loadLastSeenVersionCode(context: Context): Int =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getInt(KEY_LAST_SEEN_VERSION, 0)

    fun saveLastSeenVersionCode(context: Context, versionCode: Int) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putInt(KEY_LAST_SEEN_VERSION, versionCode)
            .apply()
    }

    fun saveLastUpdateCheck(context: Context, atMillis: Long) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putLong(KEY_LAST_UPDATE_CHECK, atMillis)
            .apply()
    }

    /**
     * The optional GitHub token. Deliberately NOT part of
     * [UserSettings]: it is stored only on this device, is never
     * included in the export JSON, and is only ever sent to
     * api.github.com as an Authorization header.
     */
    fun loadGitHubToken(context: Context): String? {
        val secret = context.getSharedPreferences(SECRET_PREFS, Context.MODE_PRIVATE)
        secret.getString(KEY_GITHUB_TOKEN, null)?.takeIf { it.isNotBlank() }?.let { return it }
        // Migrate token out of the backed-up prefs file.
        val legacy = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val old = legacy.getString(KEY_GITHUB_TOKEN, null)?.takeIf { it.isNotBlank() }
        if (old != null) {
            secret.edit().putString(KEY_GITHUB_TOKEN, old).apply()
            legacy.edit().remove(KEY_GITHUB_TOKEN).apply()
        }
        return old
    }

    fun saveGitHubToken(context: Context, token: String?) {
        val editor = context.getSharedPreferences(SECRET_PREFS, Context.MODE_PRIVATE)
            .edit()
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().remove(KEY_GITHUB_TOKEN).apply()
        if (token.isNullOrBlank()) {
            editor.remove(KEY_GITHUB_TOKEN)
        } else {
            editor.putString(KEY_GITHUB_TOKEN, token.trim())
        }
        editor.apply()
    }

    /** Last known core API budget, for the settings indicator. */
    fun saveRateInfo(
        context: Context,
        limit: Int,
        remaining: Int,
        resetEpochSec: Long
    ) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putInt(KEY_RATE_LIMIT, limit)
            .putInt(KEY_RATE_REMAINING, remaining)
            .putLong(KEY_RATE_RESET, resetEpochSec)
            .apply()
    }

    fun loadRateInfo(context: Context): GitHubApi.RateInfo? {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val limit = prefs.getInt(KEY_RATE_LIMIT, -1)
        val remaining = prefs.getInt(KEY_RATE_REMAINING, -1)
        if (limit < 0 || remaining < 0) return null
        return GitHubApi.RateInfo(
            limit, remaining, prefs.getLong(KEY_RATE_RESET, 0L)
        )
    }

    fun clearRateInfo(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .remove(KEY_RATE_LIMIT)
            .remove(KEY_RATE_REMAINING)
            .remove(KEY_RATE_RESET)
            .apply()
    }

    fun save(context: Context, settings: UserSettings) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_ONBOARDING, settings.onboardingDone)
            .putString(KEY_LANGUAGE, settings.language)
            .putBoolean(KEY_DARK, settings.themePreset.isDark)
            .putString(KEY_THEME_PRESET, settings.themePreset.name)
            .putString(KEY_ACCENT, settings.accent.name)
            .putStringSet(KEY_INTERESTS, settings.interestCategories)
            .putBoolean(KEY_UPDATE_CHECK, settings.updateCheckEnabled)
            .putStringSet(KEY_FAVORITES, settings.favorites)
            .putString(KEY_UPDATE_FREQUENCY, settings.updateFrequency.name)
            .putLong(KEY_LAST_UPDATE_CHECK, settings.lastUpdateCheckAt)
            .putBoolean(KEY_SOUND, settings.soundEnabled)
            .putBoolean(KEY_ANIMATED_BG, settings.animatedBackground)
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
