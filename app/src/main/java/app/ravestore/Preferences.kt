package app.ravestore

import android.content.Context
import androidx.compose.ui.graphics.Color

/** Vurgu rengi seçenekleri. Varsayılan, Rave Launcher'daki açık mavi. */
enum class AccentOption(
    val label: String,
    val color: Color,
    val onColor: Color
) {
    MAVI("Mavi", Color(0xFF6EC6FF), Color(0xFF06283D)),
    MOR("Mor", Color(0xFFB388FF), Color(0xFF2A1450)),
    YESIL("Yeşil", Color(0xFF7BE495), Color(0xFF0B3318)),
    TURUNCU("Turuncu", Color(0xFFFFB26B), Color(0xFF4A2600)),
    PEMBE("Pembe", Color(0xFFFF8FAB), Color(0xFF4A1020))
}

data class UserSettings(
    val onboardingDone: Boolean = false,
    val darkTheme: Boolean = true,
    val accent: AccentOption = AccentOption.MAVI,
    val interestCategories: Set<String> = emptySet(),
    val updateCheckEnabled: Boolean = true
)

/**
 * Kullanıcı tercihleri (tema, vurgu, ilgi kategorileri, güncelleme
 * kontrolü). İlk açılış kurulumu da buradaki bayrakla bir kez gösterilir;
 * v0.2'den güncelleyenlerde bayrak olmadığı için kurulum onlara da çıkar.
 */
object SettingsStore {
    private const val PREFS = "rave_store"
    private const val KEY_ONBOARDING = "onboarding_done_v3"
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
            .putBoolean(KEY_DARK, settings.darkTheme)
            .putString(KEY_ACCENT, settings.accent.name)
            .putStringSet(KEY_INTERESTS, settings.interestCategories)
            .putBoolean(KEY_UPDATE_CHECK, settings.updateCheckEnabled)
            .apply()
    }
}
