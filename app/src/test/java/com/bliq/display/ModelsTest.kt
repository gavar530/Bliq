package com.bliq.display

import com.bliq.display.data.db.HistoryEntity
import com.bliq.display.model.BuiltInPresets
import com.bliq.display.model.DisplayConfig
import com.bliq.display.model.DisplayFontStyle
import com.bliq.display.model.GradientPreset
import com.bliq.display.model.ScreenOrientationMode
import com.bliq.display.model.TextAnimationType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ModelsTest {

    @Test
    fun everyAnimationSurvivesSaveAndLoadByName() {
        TextAnimationType.entries.forEach { type ->
            assertEquals(type, TextAnimationType.fromNameSafe(type.name))
        }
    }

    @Test
    fun everyFontAndGradientSurvivesSaveAndLoadByName() {
        DisplayFontStyle.entries.forEach { assertEquals(it, DisplayFontStyle.fromNameSafe(it.name)) }
        GradientPreset.entries.forEach { assertEquals(it, GradientPreset.fromNameSafe(it.name)) }
    }

    @Test
    fun builtInPresetsNeedNoCorrection() {
        assertTrue(BuiltInPresets.items.isNotEmpty())
        BuiltInPresets.items.forEach { preset ->
            assertEquals(preset.title, preset.config, preset.config.sanitized())
        }
    }

    @Test
    fun historyEntryRestoresTheExactDesign() {
        val design = DisplayConfig(
            text = "HELLO\nWORLD",
            textColorArgb = 0xFFFF2A85L,
            backgroundColorArgb = 0xFF000000L,
            animation = TextAnimationType.SHAKE,
            animationSpeed = 2.5f,
            fontStyle = DisplayFontStyle.HEAVY_SERIF,
            neonBorder = true,
            orientationMode = ScreenOrientationMode.PORTRAIT
        )
        val restored = HistoryEntity.fromConfig(design).toDisplayConfig()
        assertEquals(design.sanitized(), restored)
    }

    @Test
    fun oldSavedValuesFromFutureOrCorruptDataFallBackSafely() {
        assertEquals(ScreenOrientationMode.SMART, ScreenOrientationMode.fromNameSafe("SOMETHING_NEW"))
        assertEquals(GradientPreset.MIDNIGHT, GradientPreset.fromNameSafe(null))
        assertEquals(DisplayFontStyle.BOLD_SANS, DisplayFontStyle.fromNameSafe(""))
    }

    @Test
    fun everyAnimationAndFontHasAUseCaseHint() {
        TextAnimationType.entries.forEach { assertTrue(it.name, it.useCaseHint.isNotBlank()) }
        DisplayFontStyle.entries.forEach { assertTrue(it.name, it.useCaseHint.isNotBlank()) }
    }
}
