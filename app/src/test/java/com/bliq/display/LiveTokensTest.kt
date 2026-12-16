package com.bliq.display

import com.bliq.display.model.LiveTokens
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

class LiveTokensTest {

    private fun millis(): Long {
        val cal = Calendar.getInstance(TimeZone.getDefault(), Locale.US)
        cal.clear()
        cal.set(2026, Calendar.DECEMBER, 16, 14, 5, 0)
        return cal.timeInMillis
    }

    @Test
    fun plainTextIsReturnedUntouched() {
        assertFalse(LiveTokens.hasTokens("HELLO {unknown}"))
        assertEquals("HELLO {unknown}", LiveTokens.expand("HELLO {unknown}", millis(), Locale.US))
    }

    @Test
    fun timeAndDateTokensAreReplaced() {
        assertTrue(LiveTokens.hasTokens("Open till 9 | {time}"))
        assertEquals("Now 14:05", LiveTokens.expand("Now {time}", millis(), Locale.US))
        assertEquals("16 Dec 2026", LiveTokens.expand("{date}", millis(), Locale.US))
        assertEquals("Wednesday", LiveTokens.expand("{day}", millis(), Locale.US))
    }

    @Test
    fun tokensWorkEvenWhenUppercased() {
        // "All caps" turns {time} into {TIME} before it is expanded.
        assertEquals("14:05", LiveTokens.expand("{TIME}", millis(), Locale.US))
    }

    @Test
    fun everyOfferedTokenIsRecognised() {
        LiveTokens.all.forEach { assertTrue(it, LiveTokens.hasTokens(it)) }
    }
}
