package com.bliq.display

import com.bliq.display.model.DisplayConfig
import com.bliq.display.model.TextAnimationType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DisplayConfigTest {

    @Test
    fun sanitizedClampsOutOfRangeValues() {
        val raw = DisplayConfig(
            text = "A".repeat(1_000),
            animationSpeed = 99f,
            manualFontSizeSp = 1_000f,
            letterSpacingSp = -50f,
            brightnessBoost = 5f
        )
        val safe = raw.sanitized()
        assertEquals(DisplayConfig.MAX_TEXT_LENGTH, safe.text.length)
        assertEquals(DisplayConfig.MAX_SPEED, safe.animationSpeed)
        assertEquals(DisplayConfig.MAX_FONT_SP, safe.manualFontSizeSp)
        assertEquals(-4f, safe.letterSpacingSp)
        assertEquals(1.0f, safe.brightnessBoost)
    }

    @Test
    fun parseHexColorHandlesValidAndInvalidInputs() {
        assertEquals(0xFF00F5D4L, DisplayConfig.parseHexColorOrNull("#00F5D4"))
        assertEquals(0xFFFFD60AL, DisplayConfig.parseHexColorOrNull("ffd60a"))
        assertNull(DisplayConfig.parseHexColorOrNull("not-a-color"))
        assertNull(DisplayConfig.parseHexColorOrNull("#123"))
    }

    @Test
    fun enumFallbackNeverThrowsOnUnknownValues() {
        assertEquals(TextAnimationType.NONE, TextAnimationType.fromNameSafe("UNKNOWN_ANIM"))
        assertEquals(TextAnimationType.NONE, TextAnimationType.fromNameSafe(null))
    }
}
