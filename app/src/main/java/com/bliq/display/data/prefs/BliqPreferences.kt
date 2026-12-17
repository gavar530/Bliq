package com.bliq.display.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.bliq.display.model.BackgroundStyleType
import com.bliq.display.model.DisplayConfig
import com.bliq.display.model.DisplayFontStyle
import com.bliq.display.model.GradientPreset
import com.bliq.display.model.ScreenOrientationMode
import com.bliq.display.model.TextAnimationType
import com.bliq.display.security.BliqCryptoManager
import com.bliq.display.ui.i18n.AppLanguage
import com.bliq.display.ui.theme.AppThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.bliqDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "bliq_preferences",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() }
)

class BliqPreferences(private val context: Context) {

    private object Keys {
        val TEXT = stringPreferencesKey("last_text")
        val TEXT_COLOR = longPreferencesKey("text_color")
        val BG_COLOR = longPreferencesKey("bg_color")
        val BG_STYLE = stringPreferencesKey("bg_style")
        val GRADIENT = stringPreferencesKey("gradient_preset")
        val ANIMATION = stringPreferencesKey("animation")
        val SPEED = floatPreferencesKey("animation_speed")
        val FONT_STYLE = stringPreferencesKey("font_style")
        val AUTO_FIT = booleanPreferencesKey("auto_fit")
        val MANUAL_FONT_SP = floatPreferencesKey("manual_font_sp")
        val LETTER_SPACING = floatPreferencesKey("letter_spacing")
        val NEON_GLOW = booleanPreferencesKey("neon_glow")
        val LED_MATRIX = booleanPreferencesKey("led_matrix")
        val NEON_BORDER = booleanPreferencesKey("neon_border")
        val MIRROR = booleanPreferencesKey("mirror_horizontal")
        val ALL_CAPS = booleanPreferencesKey("all_caps")
        val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
        val ORIENTATION = stringPreferencesKey("orientation_mode")
        val TOUCH_LOCK = booleanPreferencesKey("touch_lock_fullscreen")
        val OLED_SAVER = booleanPreferencesKey("oled_battery_saver")
        val PEAK_BRIGHTNESS = booleanPreferencesKey("peak_brightness_30s")
        val ONBOARDING_SEEN = booleanPreferencesKey("onboarding_seen")
        val APP_THEME = stringPreferencesKey("app_theme_mode")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
    }

    private fun safeData(): Flow<Preferences> = context.bliqDataStore.data.catch { exception ->
        if (exception is IOException) emit(emptyPreferences()) else throw exception
    }

    val onboardingSeen: Flow<Boolean> = safeData().map { prefs -> prefs[Keys.ONBOARDING_SEEN] ?: false }

    val themeMode: Flow<AppThemeMode> = safeData().map { prefs ->
        AppThemeMode.fromNameSafe(prefs[Keys.APP_THEME])
    }

    val language: Flow<AppLanguage> = safeData().map { prefs ->
        AppLanguage.fromNameSafe(prefs[Keys.APP_LANGUAGE])
    }

    suspend fun markOnboardingSeen() {
        context.bliqDataStore.edit { prefs -> prefs[Keys.ONBOARDING_SEEN] = true }
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.bliqDataStore.edit { prefs -> prefs[Keys.APP_THEME] = mode.name }
    }

    suspend fun setLanguage(lang: AppLanguage) {
        context.bliqDataStore.edit { prefs -> prefs[Keys.APP_LANGUAGE] = lang.name }
    }

    val savedConfig: Flow<DisplayConfig> = safeData().map { prefs ->
        val defaults = DisplayConfig()
        val storedText = prefs[Keys.TEXT]
        val decryptedText = if (storedText != null) {
            BliqCryptoManager.decryptLocal(storedText)
        } else {
            defaults.text
        }
        DisplayConfig(
            text = decryptedText,
            textColorArgb = prefs[Keys.TEXT_COLOR] ?: defaults.textColorArgb,
            backgroundColorArgb = prefs[Keys.BG_COLOR] ?: defaults.backgroundColorArgb,
            backgroundStyle = BackgroundStyleType.fromNameSafe(prefs[Keys.BG_STYLE]),
            gradientPreset = GradientPreset.fromNameSafe(prefs[Keys.GRADIENT]),
            animation = TextAnimationType.fromNameSafe(prefs[Keys.ANIMATION]),
            animationSpeed = prefs[Keys.SPEED] ?: defaults.animationSpeed,
            fontStyle = DisplayFontStyle.fromNameSafe(prefs[Keys.FONT_STYLE]),
            autoFitSize = prefs[Keys.AUTO_FIT] ?: defaults.autoFitSize,
            manualFontSizeSp = prefs[Keys.MANUAL_FONT_SP] ?: defaults.manualFontSizeSp,
            letterSpacingSp = prefs[Keys.LETTER_SPACING] ?: defaults.letterSpacingSp,
            neonGlow = prefs[Keys.NEON_GLOW] ?: defaults.neonGlow,
            ledMatrixOverlay = prefs[Keys.LED_MATRIX] ?: defaults.ledMatrixOverlay,
            neonBorder = prefs[Keys.NEON_BORDER] ?: defaults.neonBorder,
            mirrorHorizontal = prefs[Keys.MIRROR] ?: defaults.mirrorHorizontal,
            allCaps = prefs[Keys.ALL_CAPS] ?: defaults.allCaps,
            keepScreenOn = prefs[Keys.KEEP_SCREEN_ON] ?: defaults.keepScreenOn,
            orientationMode = ScreenOrientationMode.fromNameSafe(prefs[Keys.ORIENTATION]),
            touchLockInFullScreen = prefs[Keys.TOUCH_LOCK] ?: defaults.touchLockInFullScreen,
            oledBatterySaver = prefs[Keys.OLED_SAVER] ?: defaults.oledBatterySaver,
            peakBrightness30s = prefs[Keys.PEAK_BRIGHTNESS] ?: defaults.peakBrightness30s
        ).sanitized()
    }

    suspend fun saveConfig(config: DisplayConfig) {
        val safe = config.sanitized()
        val encryptedText = BliqCryptoManager.encryptLocal(safe.text)
        context.bliqDataStore.edit { prefs ->
            prefs[Keys.TEXT] = encryptedText
            prefs[Keys.TEXT_COLOR] = safe.textColorArgb
            prefs[Keys.BG_COLOR] = safe.backgroundColorArgb
            prefs[Keys.BG_STYLE] = safe.backgroundStyle.name
            prefs[Keys.GRADIENT] = safe.gradientPreset.name
            prefs[Keys.ANIMATION] = safe.animation.name
            prefs[Keys.SPEED] = safe.animationSpeed
            prefs[Keys.FONT_STYLE] = safe.fontStyle.name
            prefs[Keys.AUTO_FIT] = safe.autoFitSize
            prefs[Keys.MANUAL_FONT_SP] = safe.manualFontSizeSp
            prefs[Keys.LETTER_SPACING] = safe.letterSpacingSp
            prefs[Keys.NEON_GLOW] = safe.neonGlow
            prefs[Keys.LED_MATRIX] = safe.ledMatrixOverlay
            prefs[Keys.NEON_BORDER] = safe.neonBorder
            prefs[Keys.MIRROR] = safe.mirrorHorizontal
            prefs[Keys.ALL_CAPS] = safe.allCaps
            prefs[Keys.KEEP_SCREEN_ON] = safe.keepScreenOn
            prefs[Keys.ORIENTATION] = safe.orientationMode.name
            prefs[Keys.TOUCH_LOCK] = safe.touchLockInFullScreen
            prefs[Keys.OLED_SAVER] = safe.oledBatterySaver
            prefs[Keys.PEAK_BRIGHTNESS] = safe.peakBrightness30s
        }
    }
}
