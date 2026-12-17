package com.bliq.display

import com.bliq.display.ai.OfflineBliqAssistant
import com.bliq.display.model.BackgroundStyleType
import com.bliq.display.model.BatteryImpact
import com.bliq.display.model.DisplayConfig
import com.bliq.display.model.DisplayFontStyle
import com.bliq.display.model.ScreenOrientationMode
import com.bliq.display.model.TextAnimationType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OfflineAiTest {

    @Test
    fun lowContrastTriggersReadabilitySuggestion() {
        val poor = DisplayConfig(
            text = "HELLO",
            textColorArgb = 0xFF111827L,
            backgroundColorArgb = 0xFF0B0F1AL,
            backgroundStyle = BackgroundStyleType.SOLID
        )
        val suggestions = OfflineBliqAssistant.analyzeConfig(poor)
        assertTrue(suggestions.any { it.id == "fix_contrast" })
    }

    @Test
    fun longStaticTextSuggestsMarqueeScroll() {
        val longText = DisplayConfig(
            text = "THIS IS A VERY LONG ANNOUNCEMENT MESSAGE FOR THE SCREEN",
            animation = TextAnimationType.NONE
        )
        val suggestions = OfflineBliqAssistant.analyzeConfig(longText)
        assertTrue(suggestions.any { it.id == "auto_marquee" })
    }

    @Test
    fun hinglishPromptGeneratesShopSign() {
        val result = OfflineBliqAssistant.generateFromPrompt("dukaan ke liye open board", DisplayConfig())
        val applied = result.transform(DisplayConfig())
        assertTrue(applied.ledMatrixOverlay)
        assertTrue(applied.neonBorder)
    }

    @Test
    fun numericTextSuggestsDigitalFont() {
        val numeric = DisplayConfig(
            text = "98765 43210",
            fontStyle = DisplayFontStyle.BOLD_SANS
        )
        val suggestions = OfflineBliqAssistant.analyzeConfig(numeric)
        assertTrue(suggestions.any { it.id == "digital_numbers" })
    }

    @Test
    fun oledTrueBlackStaticHasUltraLowBatteryImpact() {
        val saver = DisplayConfig(
            backgroundColorArgb = 0xFF000000L,
            backgroundStyle = BackgroundStyleType.SOLID,
            animation = TextAnimationType.NONE,
            oledBatterySaver = true
        )
        assertEquals(BatteryImpact.ULTRA_LOW, saver.batteryImpact())
    }

    @Test
    fun wordMatchingDoesNotConfuseCardWithCar() {
        val result = OfflineBliqAssistant.generateFromPrompt("birthday card", DisplayConfig())
        assertEquals("prompt_party", result.id)
    }

    @Test
    fun hindiPromptsAreUnderstood() {
        assertEquals("prompt_shop", OfflineBliqAssistant.generateFromPrompt("दुकान खुला है", DisplayConfig()).id)
        assertEquals("prompt_sos", OfflineBliqAssistant.generateFromPrompt("मदद चाहिए", DisplayConfig()).id)
        assertEquals("prompt_party", OfflineBliqAssistant.generateFromPrompt("जन्मदिन पार्टी", DisplayConfig()).id)
    }

    @Test
    fun quotedTextInPromptBecomesTheBoardText() {
        val result = OfflineBliqAssistant.generateFromPrompt("airport pickup \"MR SHARMA\"", DisplayConfig())
        assertEquals("MR SHARMA", result.transform(DisplayConfig()).text)
    }

    @Test
    fun highContrastBoardHasNoContrastSuggestion() {
        val good = DisplayConfig(
            text = "HELLO",
            textColorArgb = 0xFFFFFFFFL,
            backgroundColorArgb = 0xFF000000L,
            backgroundStyle = BackgroundStyleType.SOLID
        )
        assertTrue(OfflineBliqAssistant.analyzeConfig(good).none { it.id == "fix_contrast" })
        assertTrue(good.contrastRatio() > 20f)
    }

    @Test
    fun generatesThreeDistinctVariationsAndExtractsModifiers() {
        val variations = OfflineBliqAssistant.generateVariations("red fast shop sale peak", DisplayConfig())
        assertEquals(3, variations.size)
        val primary = variations.first().transform(DisplayConfig())
        assertEquals(0xFFFF3B30L, primary.textColorArgb)
        assertTrue(primary.animationSpeed >= 2.0f)
        assertTrue(primary.peakBrightness30s)
    }

    @Test
    fun smartOrientationPicksLandscapeForMarqueeAndPortraitForMultiLine() {
        val marquee = DisplayConfig(text = "WELCOME", animation = TextAnimationType.MARQUEE_LEFT)
        assertEquals(ScreenOrientationMode.LANDSCAPE, OfflineBliqAssistant.recommendFullScreenOrientation(marquee))

        val multiline = DisplayConfig(text = "LINE 1\nLINE 2\nLINE 3\nLINE 4", animation = TextAnimationType.NONE)
        assertEquals(ScreenOrientationMode.PORTRAIT, OfflineBliqAssistant.recommendFullScreenOrientation(multiline))
    }
}
