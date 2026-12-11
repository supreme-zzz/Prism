package com.prism.studio.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "prism_ui_settings")

enum class FontChoice(val label: String) {
    SYSTEM("System Sans"),
    GEOMETRIC("Geometric"),
    MONOSPACE("Technical Mono")
}

data class PrismUiSettings(
    val accentColorArgb: Long = 0xFF7DD3FC,
    val glassBlurStrength: Float = 24f,
    val backgroundAnimationEnabled: Boolean = true,
    val backgroundAnimationSpeed: Float = 1.0f,
    val cornerRoundnessDp: Float = 24f,
    val fontChoice: FontChoice = FontChoice.GEOMETRIC,
    val hapticsEnabled: Boolean = true,
    val amoledBlackMode: Boolean = false
)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val ACCENT_COLOR = longPreferencesKey("accent_color_argb")
        val GLASS_BLUR = floatPreferencesKey("glass_blur_strength")
        val BG_ANIM_ENABLED = booleanPreferencesKey("bg_anim_enabled")
        val BG_ANIM_SPEED = floatPreferencesKey("bg_anim_speed")
        val CORNER_ROUNDNESS = floatPreferencesKey("corner_roundness_dp")
        val FONT_CHOICE = stringPreferencesKey("font_choice")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val AMOLED_BLACK = booleanPreferencesKey("amoled_black_mode")
    }

    val settingsFlow: Flow<PrismUiSettings> = context.settingsDataStore.data.map { prefs ->
        val fontName = prefs[Keys.FONT_CHOICE] ?: FontChoice.GEOMETRIC.name
        val parsedFont = runCatching { FontChoice.valueOf(fontName) }.getOrDefault(FontChoice.GEOMETRIC)

        PrismUiSettings(
            accentColorArgb = prefs[Keys.ACCENT_COLOR] ?: 0xFF7DD3FC,
            glassBlurStrength = prefs[Keys.GLASS_BLUR] ?: 24f,
            backgroundAnimationEnabled = prefs[Keys.BG_ANIM_ENABLED] ?: true,
            backgroundAnimationSpeed = prefs[Keys.BG_ANIM_SPEED] ?: 1.0f,
            cornerRoundnessDp = prefs[Keys.CORNER_ROUNDNESS] ?: 24f,
            fontChoice = parsedFont,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            amoledBlackMode = prefs[Keys.AMOLED_BLACK] ?: false
        )
    }

    suspend fun update(transform: (PrismUiSettings) -> PrismUiSettings) {
        context.settingsDataStore.edit { prefs ->
            val currentFont = runCatching {
                FontChoice.valueOf(prefs[Keys.FONT_CHOICE] ?: FontChoice.GEOMETRIC.name)
            }.getOrDefault(FontChoice.GEOMETRIC)

            val current = PrismUiSettings(
                accentColorArgb = prefs[Keys.ACCENT_COLOR] ?: 0xFF7DD3FC,
                glassBlurStrength = prefs[Keys.GLASS_BLUR] ?: 24f,
                backgroundAnimationEnabled = prefs[Keys.BG_ANIM_ENABLED] ?: true,
                backgroundAnimationSpeed = prefs[Keys.BG_ANIM_SPEED] ?: 1.0f,
                cornerRoundnessDp = prefs[Keys.CORNER_ROUNDNESS] ?: 24f,
                fontChoice = currentFont,
                hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
                amoledBlackMode = prefs[Keys.AMOLED_BLACK] ?: false
            )

            val next = transform(current)
            prefs[Keys.ACCENT_COLOR] = next.accentColorArgb
            prefs[Keys.GLASS_BLUR] = next.glassBlurStrength
            prefs[Keys.BG_ANIM_ENABLED] = next.backgroundAnimationEnabled
            prefs[Keys.BG_ANIM_SPEED] = next.backgroundAnimationSpeed
            prefs[Keys.CORNER_ROUNDNESS] = next.cornerRoundnessDp
            prefs[Keys.FONT_CHOICE] = next.fontChoice.name
            prefs[Keys.HAPTICS_ENABLED] = next.hapticsEnabled
            prefs[Keys.AMOLED_BLACK] = next.amoledBlackMode
        }
    }
}
