package com.bliq.display.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.bliq.display.model.BackgroundStyleType
import com.bliq.display.model.DisplayConfig
import com.bliq.display.model.DisplayFontStyle
import com.bliq.display.model.GradientPreset
import com.bliq.display.model.ScreenOrientationMode
import com.bliq.display.model.TextAnimationType

@Entity(tableName = "display_history")
data class HistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val text: String,
    val textColorArgb: Long,
    val backgroundColorArgb: Long,
    val backgroundStyle: String,
    val gradientPreset: String,
    val animation: String,
    val animationSpeed: Float,
    val fontStyle: String,
    val autoFitSize: Boolean,
    val manualFontSizeSp: Float,
    val letterSpacingSp: Float,
    val neonGlow: Boolean,
    val ledMatrixOverlay: Boolean,
    val neonBorder: Boolean,
    val mirrorHorizontal: Boolean,
    val allCaps: Boolean,
    val orientationMode: String,
    val isPinned: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis()
) {
    fun toDisplayConfig(): DisplayConfig = DisplayConfig(
        text = text,
        textColorArgb = textColorArgb,
        backgroundColorArgb = backgroundColorArgb,
        backgroundStyle = BackgroundStyleType.fromNameSafe(backgroundStyle),
        gradientPreset = GradientPreset.fromNameSafe(gradientPreset),
        animation = TextAnimationType.fromNameSafe(animation),
        animationSpeed = animationSpeed,
        fontStyle = DisplayFontStyle.fromNameSafe(fontStyle),
        autoFitSize = autoFitSize,
        manualFontSizeSp = manualFontSizeSp,
        letterSpacingSp = letterSpacingSp,
        neonGlow = neonGlow,
        ledMatrixOverlay = ledMatrixOverlay,
        neonBorder = neonBorder,
        mirrorHorizontal = mirrorHorizontal,
        allCaps = allCaps,
        orientationMode = ScreenOrientationMode.fromNameSafe(orientationMode)
    ).sanitized()

    companion object {
        fun fromConfig(config: DisplayConfig, isPinned: Boolean = false): HistoryEntity {
            val safe = config.sanitized()
            return HistoryEntity(
                text = safe.text,
                textColorArgb = safe.textColorArgb,
                backgroundColorArgb = safe.backgroundColorArgb,
                backgroundStyle = safe.backgroundStyle.name,
                gradientPreset = safe.gradientPreset.name,
                animation = safe.animation.name,
                animationSpeed = safe.animationSpeed,
                fontStyle = safe.fontStyle.name,
                autoFitSize = safe.autoFitSize,
                manualFontSizeSp = safe.manualFontSizeSp,
                letterSpacingSp = safe.letterSpacingSp,
                neonGlow = safe.neonGlow,
                ledMatrixOverlay = safe.ledMatrixOverlay,
                neonBorder = safe.neonBorder,
                mirrorHorizontal = safe.mirrorHorizontal,
                allCaps = safe.allCaps,
                orientationMode = safe.orientationMode.name,
                isPinned = isPinned,
                createdAtMillis = System.currentTimeMillis()
            )
        }
    }
}
