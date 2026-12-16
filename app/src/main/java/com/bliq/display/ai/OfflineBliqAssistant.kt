package com.bliq.display.ai

import com.bliq.display.model.BackgroundStyleType
import com.bliq.display.model.DisplayConfig
import com.bliq.display.model.DisplayFontStyle
import com.bliq.display.model.GradientPreset
import com.bliq.display.model.ScreenOrientationMode
import com.bliq.display.model.TextAnimationType
import java.util.Locale

data class AiSuggestion(
    val id: String,
    val title: String,
    val reason: String,
    val badge: String,
    val previewConfig: DisplayConfig,
    val transform: (DisplayConfig) -> DisplayConfig
)

/**
 * 100% offline, instant, rule-based design assistant for Bliq (no model download, no internet).
 * Understands English + Hinglish prompts and performs real-time readability,
 * battery, and layout intelligence on the current DisplayConfig.
 */
object OfflineBliqAssistant {

    val quickPromptChips: List<String> = listOf(
        "Airport pickup sign",
        "Shop open neon board",
        "Car windshield HUD",
        "Concert party wave",
        "Battery saver dark",
        "Emergency SOS alert"
    )

    /** Generates smart contextual suggestions by analyzing the live DisplayConfig. */
    fun analyzeConfig(config: DisplayConfig): List<AiSuggestion> {
        val suggestions = mutableListOf<AiSuggestion>()
        val trimmed = config.text.trim()

        // 1. Readability / Contrast Check
        if (config.contrastRatio() < 4.5f) {
            val transform: (DisplayConfig) -> DisplayConfig = {
                it.copy(
                    textColorArgb = 0xFFFFD60AL,
                    backgroundColorArgb = 0xFF000000L,
                    backgroundStyle = BackgroundStyleType.SOLID,
                    neonGlow = false
                )
            }
            suggestions += AiSuggestion(
                id = "fix_contrast",
                title = "Boost Readability (High Contrast)",
                reason = "Current contrast is low (${String.format(java.util.Locale.US, "%.1f", config.contrastRatio())}:1). Switch to high-visibility Electric Yellow on Black.",
                badge = "Readability",
                previewConfig = transform(config),
                transform = transform
            )
        }

        // 2. Long text optimization
        if (trimmed.length > 26 && config.animation == TextAnimationType.NONE) {
            val transform: (DisplayConfig) -> DisplayConfig = {
                it.copy(
                    animation = TextAnimationType.MARQUEE_LEFT,
                    animationSpeed = 1.25f,
                    orientationMode = ScreenOrientationMode.LANDSCAPE
                )
            }
            suggestions += AiSuggestion(
                id = "auto_marquee",
                title = "Switch to Smooth LED Scroll",
                reason = "Your message has ${trimmed.length} chars. Scrolling Left keeps text huge and readable from far away.",
                badge = "Layout",
                previewConfig = transform(config),
                transform = transform
            )
        }

        // 3. Number / Scoreboard detection
        val isMostlyNumbers = trimmed.isNotEmpty() &&
            trimmed.count { it.isDigit() || it == ':' || it == '-' || it == ' ' || it == '+' } >= trimmed.length * 0.75
        if (isMostlyNumbers && config.fontStyle != DisplayFontStyle.DIGITAL) {
            val transform: (DisplayConfig) -> DisplayConfig = {
                it.copy(
                    fontStyle = DisplayFontStyle.DIGITAL,
                    animation = TextAnimationType.NONE,
                    autoFitSize = true
                )
            }
            suggestions += AiSuggestion(
                id = "digital_numbers",
                title = "Use Digital Mono for Numbers",
                reason = "Detected digits/score. Digital Mono aligns numbers cleanly like a pro LED board.",
                badge = "Smart Font",
                previewConfig = transform(config),
                transform = transform
            )
        }

        // 4. OLED Battery Saver suggestion
        if (!config.oledBatterySaver &&
            (config.animation == TextAnimationType.DISCO || config.backgroundStyle == BackgroundStyleType.STROBE)
        ) {
            val transform: (DisplayConfig) -> DisplayConfig = {
                it.copy(
                    backgroundStyle = BackgroundStyleType.SOLID,
                    backgroundColorArgb = 0xFF000000L,
                    oledBatterySaver = true,
                    animation = TextAnimationType.PULSE,
                    animationSpeed = 0.8f
                )
            }
            suggestions += AiSuggestion(
                id = "battery_saver",
                title = "Enable OLED Battery Saver",
                reason = "Strobe/Disco drains battery faster. Pure Black OLED glow extends screen-on battery life.",
                badge = "Battery",
                previewConfig = transform(config),
                transform = transform
            )
        }

        // 5. Touch-lock recommendation for crowd/dashboard
        if (!config.touchLockInFullScreen && trimmed.isNotEmpty() && config.animation in SCROLLING) {
            val transform: (DisplayConfig) -> DisplayConfig = {
                it.copy(touchLockInFullScreen = true)
            }
            suggestions += AiSuggestion(
                id = "touch_lock",
                title = "Enable Fullscreen Touch-Lock",
                reason = "Prevents accidental taps when holding your phone up in crowds or on a car dashboard.",
                badge = "Pro UX",
                previewConfig = transform(config),
                transform = transform
            )
        }

        return suggestions.take(3)
    }

    /**
     * Parses natural-language English or Hinglish prompt into a complete, ready-to-use DisplayConfig.
     */
    fun generateFromPrompt(prompt: String, current: DisplayConfig): AiSuggestion {
        val words = tokenize(prompt)

        return when {
            words.hasWord("airport", "taxi", "pickup", "cab", "station", "driver", "एयरपोर्ट", "टैक्सी", "पिकअप", "स्टेशन", "ड्राइवर") -> {
                val transform: (DisplayConfig) -> DisplayConfig = {
                    it.copy(
                        text = extractQuotedOrDefault(prompt, it.text, "AIRPORT PICKUP"),
                        textColorArgb = 0xFF000000L,
                        backgroundColorArgb = 0xFFFFD60AL,
                        backgroundStyle = BackgroundStyleType.SOLID,
                        fontStyle = DisplayFontStyle.BOLD_SANS,
                        animation = TextAnimationType.NONE,
                        allCaps = true,
                        neonGlow = false,
                        oledBatterySaver = false,
                        orientationMode = ScreenOrientationMode.LANDSCAPE
                    )
                }
                AiSuggestion(
                    id = "prompt_pickup",
                    title = "Airport / Pickup Board",
                    reason = "High-contrast black on electric yellow in Landscape for instant visibility from distance.",
                    badge = "Smart Design",
                    previewConfig = transform(current),
                    transform = transform
                )
            }

            words.hasWord("car", "windshield", "hud", "mirror", "sheesha", "gaadi", "कार", "गाड़ी", "शीशा") -> {
                val transform: (DisplayConfig) -> DisplayConfig = {
                    it.copy(
                        text = extractQuotedOrDefault(prompt, it.text, "FOLLOW ME"),
                        textColorArgb = 0xFF39FF14L,
                        backgroundColorArgb = 0xFF000000L,
                        backgroundStyle = BackgroundStyleType.SOLID,
                        mirrorHorizontal = true,
                        oledBatterySaver = true,
                        neonGlow = true,
                        animation = TextAnimationType.NONE
                    )
                }
                AiSuggestion(
                    id = "prompt_hud",
                    title = "Car Windshield Mirror HUD",
                    reason = "Horizontal mirror flip enabled on Pure Black OLED background for windshield reflection.",
                    badge = "Smart Design",
                    previewConfig = transform(current),
                    transform = transform
                )
            }

            words.hasWord("shop", "dukaan", "open", "sale", "offer", "cafe", "store", "दुकान", "खुला", "ऑफर", "सेल", "कैफे") -> {
                val transform: (DisplayConfig) -> DisplayConfig = {
                    it.copy(
                        text = extractQuotedOrDefault(prompt, it.text, "OPEN NOW • WELCOME"),
                        textColorArgb = 0xFF00F5D4L,
                        backgroundColorArgb = 0xFF0B0F1AL,
                        backgroundStyle = BackgroundStyleType.SOLID,
                        animation = TextAnimationType.MARQUEE_LEFT,
                        animationSpeed = 1.2f,
                        ledMatrixOverlay = true,
                        neonBorder = true,
                        neonGlow = true,
                        touchLockInFullScreen = true
                    )
                }
                AiSuggestion(
                    id = "prompt_shop",
                    title = "Shop / Cafe Neon Sign",
                    reason = "Neon Cyan + LED Dot-Matrix + Glowing Border for storefront visibility.",
                    badge = "Smart Design",
                    previewConfig = transform(current),
                    transform = transform
                )
            }

            words.hasWord("party", "concert", "dj", "birthday", "bday", "club", "dance", "wave", "पार्टी", "जन्मदिन", "बर्थडे", "डीजे") -> {
                val transform: (DisplayConfig) -> DisplayConfig = {
                    it.copy(
                        text = extractQuotedOrDefault(prompt, it.text, "LET'S PARTY!"),
                        backgroundStyle = BackgroundStyleType.GRADIENT,
                        gradientPreset = GradientPreset.VIOLET,
                        animation = TextAnimationType.RAINBOW,
                        animationSpeed = 1.5f,
                        neonGlow = true,
                        neonBorder = true,
                        oledBatterySaver = false,
                        orientationMode = ScreenOrientationMode.LANDSCAPE
                    )
                }
                AiSuggestion(
                    id = "prompt_party",
                    title = "Concert / Party LED Banner",
                    reason = "Vibrant Violet Gradient with Rainbow glow for dark venues and concerts.",
                    badge = "Smart Design",
                    previewConfig = transform(current),
                    transform = transform
                )
            }

            words.hasWord("battery", "power", "saver", "dark", "night", "sleep", "bachao", "बैटरी", "रात") -> {
                val transform: (DisplayConfig) -> DisplayConfig = {
                    it.copy(
                        textColorArgb = 0xFF72EFDDL,
                        backgroundColorArgb = 0xFF000000L,
                        backgroundStyle = BackgroundStyleType.SOLID,
                        oledBatterySaver = true,
                        animation = TextAnimationType.NONE,
                        neonGlow = false,
                        ledMatrixOverlay = false,
                        neonBorder = false
                    )
                }
                AiSuggestion(
                    id = "prompt_battery",
                    title = "Ultra Battery-Saver Board",
                    reason = "True-black OLED pixels off + static soft mint text for minimal battery & RAM usage.",
                    badge = "Battery",
                    previewConfig = transform(current),
                    transform = transform
                )
            }

            words.hasWord("sos", "help", "emergency", "alert", "danger", "madad", "मदद", "खतरा", "आपातकाल") -> {
                val transform: (DisplayConfig) -> DisplayConfig = {
                    it.copy(
                        text = extractQuotedOrDefault(prompt, it.text, "NEED HELP"),
                        textColorArgb = 0xFFFFFFFFL,
                        backgroundColorArgb = 0xFFD90429L,
                        backgroundStyle = BackgroundStyleType.SOLID,
                        animation = TextAnimationType.BLINK,
                        animationSpeed = 1.6f,
                        allCaps = true,
                        neonGlow = false,
                        oledBatterySaver = false
                    )
                }
                AiSuggestion(
                    id = "prompt_sos",
                    title = "High-Alert SOS Beacon",
                    reason = "Signal Red background with crisp blinking white text for urgent attention.",
                    badge = "Emergency",
                    previewConfig = transform(current),
                    transform = transform
                )
            }

            else -> {
                val smartAnim = if (current.text.length > 22) {
                    TextAnimationType.MARQUEE_LEFT
                } else {
                    TextAnimationType.PULSE
                }
                val transform: (DisplayConfig) -> DisplayConfig = {
                    it.copy(
                        textColorArgb = 0xFF00F5D4L,
                        backgroundStyle = BackgroundStyleType.GRADIENT,
                        gradientPreset = GradientPreset.MIDNIGHT,
                        animation = smartAnim,
                        animationSpeed = 1.15f,
                        neonGlow = true,
                        autoFitSize = true
                    )
                }
                AiSuggestion(
                    id = "prompt_smart_default",
                    title = "Studio Polish",
                    reason = "Balanced contrast, smooth ${smartAnim.label} motion, and neon glow tailored to your text.",
                    badge = "Smart Design",
                    previewConfig = transform(current),
                    transform = transform
                )
            }
        }
    }

    private val SCROLLING = setOf(
        TextAnimationType.MARQUEE_LEFT,
        TextAnimationType.MARQUEE_RIGHT,
        TextAnimationType.SCROLL_UP,
        TextAnimationType.SCROLL_DOWN
    )

    // Letters, combining marks (Hindi matras) and digits make a word; everything else separates.
    private val WORD_SPLIT = Regex("[^\\p{L}\\p{M}\\p{N}]+")

    private fun tokenize(prompt: String): List<String> =
        prompt.lowercase(Locale.ROOT).split(WORD_SPLIT).filter { it.isNotEmpty() }

    /** Whole-word match; longer keywords (4+ chars) also match their endings, like "opening". */
    private fun List<String>.hasWord(vararg keywords: String): Boolean = any { token ->
        keywords.any { kw -> token == kw || (kw.length >= 4 && token.startsWith(kw)) }
    }

    private fun extractQuotedOrDefault(
        prompt: String,
        currentText: String,
        fallback: String
    ): String {
        val quoted = Regex("\"([^\"]{1,120})\"").find(prompt)?.groupValues?.getOrNull(1)
        return when {
            !quoted.isNullOrBlank() -> quoted
            currentText.isNotBlank() && currentText != "HELLO 2026" -> currentText
            else -> fallback
        }
    }
}
