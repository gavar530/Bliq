package com.bliq.display.model

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Live placeholders that can be typed inside any text and are replaced on screen every second:
 *  {time}   -> 14:05        {time12} -> 2:05 PM
 *  {date}   -> 16 Dec 2026  {day}    -> Wednesday
 * Great for shop-hours boards, queue screens and desk signs. Works fully offline.
 */
object LiveTokens {
    private val TOKEN = Regex("\\{(time|time12|date|day)\\}", RegexOption.IGNORE_CASE)

    /** Tokens offered as one-tap chips in the editor. */
    val all: List<String> = listOf("{time}", "{time12}", "{date}", "{day}")

    fun hasTokens(text: String): Boolean = TOKEN.containsMatchIn(text)

    fun expand(text: String, nowMillis: Long, locale: Locale = Locale.getDefault()): String {
        if (!hasTokens(text)) return text
        val now = Date(nowMillis)
        return TOKEN.replace(text) { match ->
            val pattern = when (match.groupValues[1].lowercase(Locale.ROOT)) {
                "time" -> "HH:mm"
                "time12" -> "h:mm a"
                "date" -> "dd MMM yyyy"
                else -> "EEEE"
            }
            SimpleDateFormat(pattern, locale).format(now)
        }
    }
}
