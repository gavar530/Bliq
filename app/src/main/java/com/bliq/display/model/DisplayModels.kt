package com.bliq.display.model

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

enum class TextAnimationType(val label: String, val labelHi: String, val useCaseHint: String) {
    NONE("Static", "स्थिर", "Zero battery drain • Best for numbers & signs"),
    MARQUEE_LEFT("Scroll Left", "बाएँ स्क्रॉल", "Classic LED banner for long messages"),
    MARQUEE_RIGHT("Scroll Right", "दाएँ स्क्रॉल", "Reverse ticker scroll"),
    BOUNCE("Bounce", "बाउंस", "Playful hop for parties & greetings"),
    PULSE("Pulse", "पल्स", "Smooth heartbeat glow to grab attention"),
    BLINK("Blink", "ब्लिंक", "High-alert flashing text"),
    WAVE("Wave", "वेव", "Concert & crowd wave effect"),
    TYPEWRITER("Typewriter", "टाइपराइटर", "Dramatic letter-by-letter reveal"),
    RAINBOW("Rainbow", "रेनबो", "Cycling RGB spectrum colors"),
    SCROLL_UP("Scroll Up", "ऊपर स्क्रॉल", "Movie credits & announcements"),
    SCROLL_DOWN("Scroll Down", "नीचे स्क्रॉल", "Top-down waterfall reveal"),
    SHAKE("Shake", "शेक", "Urgent attention-grabbing vibration"),
    ZOOM("Zoom In", "ज़ूम इन", "Big reveal entrance"),
    FADE("Fade", "फेड", "Calm, ambient breathing text"),
    DISCO("Disco BG", "डिस्को", "Party strobe background");

    fun displayLabel(isHindi: Boolean): String = if (isHindi) labelHi else label

    companion object {
        fun fromNameSafe(name: String?): TextAnimationType =
            entries.firstOrNull { it.name == name } ?: NONE
    }
}

enum class BackgroundStyleType(val label: String, val labelHi: String, val useCaseHint: String) {
    SOLID("Solid", "सॉलिड", "Clean & crisp; #000000 saves OLED battery"),
    GRADIENT("Gradient", "ग्रेडिएंट", "Rich multi-tone studio backdrop"),
    STROBE("Flash", "फ्लैश", "High-visibility emergency / party strobe");

    fun displayLabel(isHindi: Boolean): String = if (isHindi) labelHi else label

    companion object {
        fun fromNameSafe(name: String?): BackgroundStyleType =
            entries.firstOrNull { it.name == name } ?: SOLID
    }
}

enum class DisplayFontStyle(
    val label: String,
    val useCaseHint: String,
    val fontFamily: FontFamily,
    val defaultWeight: FontWeight,
    val defaultItalic: Boolean = false
) {
    BOLD_SANS("Bold Sans", "Max distance legibility", FontFamily.SansSerif, FontWeight.Black),
    DIGITAL("Digital Mono", "Scoreboards, timers & numbers", FontFamily.Monospace, FontWeight.ExtraBold),
    CLASSIC_SERIF("Classic Serif", "Formal events & quotes", FontFamily.Serif, FontWeight.Bold),
    LIGHT_CLEAN("Clean Thin", "Minimal aesthetic display", FontFamily.SansSerif, FontWeight.Medium),
    ITALIC_PRO("Italic Pro", "Dynamic sports & speed feel", FontFamily.SansSerif, FontWeight.ExtraBold, true),
    CURSIVE("Script", "Birthdays, cafes & invitations", FontFamily.Cursive, FontWeight.Bold),
    HEAVY_SERIF("Heavy Serif", "Headline poster style", FontFamily.Serif, FontWeight.Black),
    SOFT_MONO("Soft Mono", "Clean code / terminal look", FontFamily.Monospace, FontWeight.Medium);

    companion object {
        fun fromNameSafe(name: String?): DisplayFontStyle =
            entries.firstOrNull { it.name == name } ?: BOLD_SANS
    }
}

enum class ScreenOrientationMode(val label: String, val labelHi: String) {
    SMART("Smart Auto", "स्मार्ट ऑटो"),
    AUTO("Sensor", "सेंसर"),
    LANDSCAPE("Landscape", "चौड़ा"),
    PORTRAIT("Portrait", "खड़ा");

    fun displayLabel(isHindi: Boolean): String = if (isHindi) labelHi else label

    companion object {
        fun fromNameSafe(name: String?): ScreenOrientationMode =
            entries.firstOrNull { it.name == name } ?: SMART
    }
}

enum class GradientPreset(
    val label: String,
    val startArgb: Long,
    val endArgb: Long
) {
    SKY_BLUSH("Sky Blush", 0xFFBAE6FDL, 0xFFFBCFE8L),
    MIDNIGHT("Midnight", 0xFF090D1AL, 0xFF1E2952L),
    VELVET_NOIR("Velvet Noir", 0xFF0A0A12L, 0xFF2B133DL),
    ROSE_QUARTZ("Rose Quartz", 0xFF3B1235L, 0xFFB83280L),
    ARCTIC_MIST("Arctic Mist", 0xFFE0F2FEL, 0xFFFCE7F3L),
    SAPPHIRE("Sapphire", 0xFF0F172AL, 0xFF1D4ED8L),
    SUNSET("Sunset", 0xFFFF512FL, 0xFFDD2476L),
    ROYAL("Royal", 0xFF141E30L, 0xFF243B55L),
    LAVA("Lava", 0xFF4A0000L, 0xFFB31217L),
    VIOLET("Violet", 0xFF2E0249L, 0xFF570A57L),
    GOLD("Champagne", 0xFF2C2206L, 0xFF8C6D1FL),
    OCEAN("Ocean", 0xFF0575E6L, 0xFF021B79L),
    AURORA("Aurora", 0xFF1A2980L, 0xFF26D0CEL),
    CANDY("Candy", 0xFFEC008CL, 0xFFFC6767L),
    FIRE("Fire", 0xFFF12711L, 0xFFF5AF19L),
    CYBER("Cyber", 0xFF0F2027L, 0xFF2C5364L),
    EMERALD("Emerald", 0xFF093028L, 0xFF237A57L),
    STEEL("Steel", 0xFF232526L, 0xFF414345L);

    companion object {
        fun fromNameSafe(name: String?): GradientPreset =
            entries.firstOrNull { it.name == name } ?: MIDNIGHT
    }
}

enum class BatteryImpact(val label: String, val labelHi: String) {
    ULTRA_LOW("Ultra-Low OLED", "कम खपत OLED"),
    BALANCED("Balanced", "संतुलित"),
    HIGH("High Power", "अधिक खपत");

    fun displayLabel(isHindi: Boolean): String = if (isHindi) labelHi else label
}

data class ColorPairPreset(
    val name: String,
    val nameHi: String,
    val textArgb: Long,
    val bgArgb: Long,
    val useGradient: GradientPreset? = null,
    val neonGlow: Boolean = false
)

enum class ColorCategory(val label: String, val labelHi: String, val swatches: List<Long>) {
    STUDIO(
        "Studio",
        "स्टूडियो",
        listOf(
            0xFFFFFFFFL, 0xFF0B0F1AL, 0xFF000000L, 0xFF6EA8FEL,
            0xFFF472B6L, 0xFFF5C77AL, 0xFFA78BFAL, 0xFF38BDF8L,
            0xFF1E293BL, 0xFFF1F5F9L
        )
    ),
    SKY_PINK(
        "Sky & Pink",
        "स्काई व पिंक",
        listOf(
            0xFFE0F2FEL, 0xFFBAE6FDL, 0xFF7DD3FCL, 0xFF38BDF8L,
            0xFF2563EBL, 0xFFFCE7F3L, 0xFFFBCFE8L, 0xFFF9A8D4L,
            0xFFEC4899L, 0xFFDB2777L
        )
    ),
    VIVID(
        "Vivid",
        "चमकीले",
        listOf(
            0xFFFFD60AL, 0xFFFF2A85L, 0xFFFF6B00L, 0xFF3A86FFL,
            0xFF9B5DE5L, 0xFFFF3B30L, 0xFFFFB703L, 0xFF00B4D8L,
            0xFFFF6F61L, 0xFF39FF14L
        )
    ),
    CONTRAST(
        "High Contrast",
        "हाई कंट्रास्ट",
        listOf(
            0xFFFFFFFFL, 0xFF000000L, 0xFFFFD60AL, 0xFFD90429L,
            0xFF003566L, 0xFF111827L, 0xFF2B0707L, 0xFF3B0764L,
            0xFFFF6F00L, 0xFF0F172AL
        )
    );

    fun displayLabel(isHindi: Boolean): String = if (isHindi) labelHi else label
}

data class DisplayConfig(
    val text: String = "HELLO 2026",
    val textColorArgb: Long = 0xFFF8FAFC,
    val backgroundColorArgb: Long = 0xFF090D1AL,
    val backgroundStyle: BackgroundStyleType = BackgroundStyleType.SOLID,
    val gradientPreset: GradientPreset = GradientPreset.MIDNIGHT,
    val animation: TextAnimationType = TextAnimationType.NONE,
    val animationSpeed: Float = 1.0f,
    val fontStyle: DisplayFontStyle = DisplayFontStyle.BOLD_SANS,
    val autoFitSize: Boolean = true,
    val manualFontSizeSp: Float = 110f,
    val letterSpacingSp: Float = 2f,
    val neonGlow: Boolean = true,
    val ledMatrixOverlay: Boolean = false,
    val neonBorder: Boolean = false,
    val mirrorHorizontal: Boolean = false,
    val allCaps: Boolean = false,
    val keepScreenOn: Boolean = true,
    val orientationMode: ScreenOrientationMode = ScreenOrientationMode.SMART,
    val brightnessBoost: Float = -1f, // -1f means use system default
    val touchLockInFullScreen: Boolean = false,
    val oledBatterySaver: Boolean = false,
    val peakBrightness30s: Boolean = false
) {
    fun sanitized(): DisplayConfig = copy(
        text = text.take(MAX_TEXT_LENGTH),
        animationSpeed = animationSpeed.coerceIn(MIN_SPEED, MAX_SPEED),
        manualFontSizeSp = manualFontSizeSp.coerceIn(MIN_FONT_SP, MAX_FONT_SP),
        letterSpacingSp = letterSpacingSp.coerceIn(-4f, 24f),
        brightnessBoost = if (brightnessBoost < 0f) -1f else brightnessBoost.coerceIn(0.1f, 1.0f)
    )

    val effectiveText: String
        get() = if (allCaps) text.uppercase() else text

    val textColor: Color
        get() = Color(textColorArgb.toInt())

    val backgroundColor: Color
        get() = if (oledBatterySaver && backgroundStyle == BackgroundStyleType.SOLID) {
            Color.Black
        } else {
            Color(backgroundColorArgb.toInt())
        }

    /** WCAG 2.1 contrast ratio between text and effective background (1.0 .. 21.0). */
    fun contrastRatio(): Float {
        val bgArgb = when {
            oledBatterySaver && backgroundStyle == BackgroundStyleType.SOLID -> 0xFF000000L
            backgroundStyle == BackgroundStyleType.GRADIENT -> gradientPreset.startArgb
            else -> backgroundColorArgb
        }
        val l1 = relativeLuminance(textColorArgb)
        val l2 = relativeLuminance(bgArgb)
        val brighter = max(l1, l2)
        val darker = min(l1, l2)
        return ((brighter + 0.05) / (darker + 0.05)).toFloat()
    }

    fun readabilityBadge(isHindi: Boolean = false): String {
        val ratio = contrastRatio()
        val formatted = String.format(java.util.Locale.US, "%.1f", ratio)
        return if (isHindi) {
            when {
                ratio >= 7.0f -> "बेहद साफ़ ($formatted:1)"
                ratio >= 4.5f -> "अच्छा ($formatted:1)"
                else -> "कम कंट्रास्ट ($formatted:1)"
            }
        } else {
            when {
                ratio >= 7.0f -> "Ultra Clear ($formatted:1)"
                ratio >= 4.5f -> "Good ($formatted:1)"
                else -> "Low Contrast ($formatted:1)"
            }
        }
    }

    fun batteryImpact(): BatteryImpact = when {
        animation == TextAnimationType.NONE &&
            backgroundStyle == BackgroundStyleType.SOLID &&
            (oledBatterySaver || (backgroundColorArgb and 0xFFFFFFL) == 0L) -> BatteryImpact.ULTRA_LOW
        animation == TextAnimationType.DISCO ||
            backgroundStyle == BackgroundStyleType.STROBE ||
            peakBrightness30s -> BatteryImpact.HIGH
        else -> BatteryImpact.BALANCED
    }

    companion object {
        const val MAX_TEXT_LENGTH = 500
        const val MIN_SPEED = 0.25f
        const val MAX_SPEED = 4.0f
        const val MIN_FONT_SP = 28f
        const val MAX_FONT_SP = 340f

        private fun relativeLuminance(argb: Long): Double {
            fun channel(shift: Int): Double {
                val c = ((argb shr shift) and 0xFFL) / 255.0
                return if (c <= 0.03928) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
            }
            return 0.2126 * channel(16) + 0.7152 * channel(8) + 0.0722 * channel(0)
        }

        val CURATED_PAIRS: List<ColorPairPreset> = listOf(
            ColorPairPreset("Obsidian Ice", "ऑब्सिडियन आइस", 0xFFF8FAFC, 0xFF090D1AL, neonGlow = true),
            ColorPairPreset("Sky & Blush", "स्काई और पिंक", 0xFF0F172AL, 0xFFE0F2FEL, GradientPreset.SKY_BLUSH, neonGlow = false),
            ColorPairPreset("Rose Velvet", "रोज़ वेलवेट", 0xFFFFD6ECL, 0xFF1A0B1FL, GradientPreset.ROSE_QUARTZ, neonGlow = true),
            ColorPairPreset("Sapphire Glow", "सैफायर ग्लो", 0xFF93C5FDL, 0xFF070B18L, GradientPreset.SAPPHIRE, neonGlow = true),
            ColorPairPreset("Taxi Yellow", "टैक्सी येलो", 0xFF000000L, 0xFFFFD60AL, neonGlow = false),
            ColorPairPreset("Champagne Noir", "शैम्पेन ब्लैक", 0xFFF5C77AL, 0xFF000000L, neonGlow = true),
            ColorPairPreset("Crimson Alert", "अलर्ट रेड", 0xFFFFFFFFL, 0xFFD90429L, neonGlow = false),
            ColorPairPreset("Sakura Light", "सकुरा लाइट", 0xFF831843L, 0xFFFCE7F3L, neonGlow = false),
            ColorPairPreset("Sunset Vibe", "सनसेट वाइब", 0xFFFFFFFFL, 0xFFFF512FL, GradientPreset.SUNSET, neonGlow = true),
            ColorPairPreset("Pure Minimal", "प्योर मिनिमल", 0xFF0F172AL, 0xFFFFFFFFL, neonGlow = false)
        )

        val TEXT_COLOR_PRESETS: List<Long> = listOf(
            0xFFFFFFFFL, // Pure White
            0xFF6EA8FEL, // Sapphire Blue
            0xFFF472B6L, // Rose Pink
            0xFFFFD60AL, // Electric Yellow
            0xFFF5C77AL, // Champagne Gold
            0xFF38BDF8L, // Sky Blue
            0xFFA78BFAL, // Iris Violet
            0xFFFF6B00L, // Vivid Orange
            0xFFFF3B30L, // Signal Red
            0xFF000000L, // Pure Black
            0xFFFF2A85L, // Hot Pink
            0xFF00B4D8L, // Azure
            0xFFFFB703L, // Amber
            0xFF39FF14L, // Matrix Green
            0xFFFF6F61L, // Coral
            0xFF00F5D4L  // Cyan
        )

        val BG_COLOR_PRESETS: List<Long> = listOf(
            0xFF090D1AL, // Deep Obsidian
            0xFF000000L, // Pure Black (OLED Saver)
            0xFFFFFFFFL, // Pure White
            0xFFE0F2FEL, // Light Sky
            0xFFFCE7F3L, // Light Blush Pink
            0xFF141B2DL, // Deep Navy
            0xFF1B0B2EL, // Deep Purple
            0xFF2B0707L, // Deep Crimson
            0xFFFFD60AL, // Warning Yellow
            0xFF003566L, // Royal Blue
            0xFF1E293BL, // Slate
            0xFF3B0764L, // Rich Violet
            0xFFD90429L, // Alert Red
            0xFF111827L, // Charcoal
            0xFF7C2D12L, // Burnt Brown
            0xFFFF6F00L  // Signal Orange
        )

        fun parseHexColorOrNull(raw: String): Long? {
            val cleaned = raw.trim().removePrefix("#").uppercase()
            val fullHex = when (cleaned.length) {
                6 -> "FF$cleaned"
                8 -> cleaned
                else -> return null
            }
            return fullHex.toLongOrNull(16)
        }

        fun formatHexColor(argb: Long): String {
            return String.format(java.util.Locale.US, "#%06X", (argb and 0xFFFFFFL))
        }
    }
}

data class QuickPreset(
    val title: String,
    val scenarioTag: String,
    val config: DisplayConfig
)

object BuiltInPresets {
    val items: List<QuickPreset> = listOf(
        QuickPreset(
            title = "Studio Neon",
            scenarioTag = "Shop / Cafe",
            config = DisplayConfig(
                text = "OPEN NOW",
                textColorArgb = 0xFF93C5FDL,
                backgroundColorArgb = 0xFF090D1AL,
                animation = TextAnimationType.PULSE,
                neonGlow = true,
                ledMatrixOverlay = true,
                neonBorder = true
            )
        ),
        QuickPreset(
            title = "Sky Blush",
            scenarioTag = "Welcome / Desk",
            config = DisplayConfig(
                text = "WELCOME",
                textColorArgb = 0xFF0F172AL,
                backgroundStyle = BackgroundStyleType.GRADIENT,
                gradientPreset = GradientPreset.SKY_BLUSH,
                fontStyle = DisplayFontStyle.BOLD_SANS,
                animation = TextAnimationType.NONE,
                neonGlow = false
            )
        ),
        QuickPreset(
            title = "Big Number",
            scenarioTag = "Phone / Token",
            config = DisplayConfig(
                text = "98765 43210",
                textColorArgb = 0xFFFFD60AL,
                backgroundColorArgb = 0xFF000000L,
                fontStyle = DisplayFontStyle.DIGITAL,
                animation = TextAnimationType.NONE,
                neonGlow = false,
                autoFitSize = true,
                oledBatterySaver = true
            )
        ),
        QuickPreset(
            title = "LED Banner",
            scenarioTag = "Events / Stage",
            config = DisplayConfig(
                text = "WELCOME TO THE SHOW!",
                textColorArgb = 0xFFF472B6L,
                backgroundColorArgb = 0xFF090D1AL,
                animation = TextAnimationType.MARQUEE_LEFT,
                animationSpeed = 1.4f,
                ledMatrixOverlay = true,
                neonGlow = true
            )
        ),
        QuickPreset(
            title = "Taxi / Pickup",
            scenarioTag = "Airport / Station",
            config = DisplayConfig(
                text = "AIRPORT PICKUP",
                textColorArgb = 0xFF000000L,
                backgroundColorArgb = 0xFFFFD60AL,
                animation = TextAnimationType.NONE,
                neonGlow = false,
                allCaps = true,
                orientationMode = ScreenOrientationMode.LANDSCAPE
            )
        ),
        QuickPreset(
            title = "Car HUD",
            scenarioTag = "Windshield Mirror",
            config = DisplayConfig(
                text = "FOLLOW ME",
                textColorArgb = 0xFFFFFFFFL,
                backgroundColorArgb = 0xFF000000L,
                fontStyle = DisplayFontStyle.BOLD_SANS,
                animation = TextAnimationType.NONE,
                mirrorHorizontal = true,
                oledBatterySaver = true,
                neonGlow = true
            )
        ),
        QuickPreset(
            title = "Party Wave",
            scenarioTag = "Concert / Crowd",
            config = DisplayConfig(
                text = "LET'S GO!",
                textColorArgb = 0xFFFFFFFFL,
                backgroundStyle = BackgroundStyleType.GRADIENT,
                gradientPreset = GradientPreset.ROSE_QUARTZ,
                animation = TextAnimationType.RAINBOW,
                animationSpeed = 1.6f,
                neonGlow = true,
                neonBorder = true
            )
        ),
        QuickPreset(
            title = "Birthday",
            scenarioTag = "Celebration",
            config = DisplayConfig(
                text = "HAPPY BIRTHDAY!",
                textColorArgb = 0xFFFFFFFFL,
                backgroundStyle = BackgroundStyleType.GRADIENT,
                gradientPreset = GradientPreset.CANDY,
                animation = TextAnimationType.BOUNCE,
                animationSpeed = 1.2f,
                neonGlow = true
            )
        ),
        QuickPreset(
            title = "Scoreboard",
            scenarioTag = "Sports / Match",
            config = DisplayConfig(
                text = "3 : 2",
                textColorArgb = 0xFFF5C77AL,
                backgroundColorArgb = 0xFF000000L,
                fontStyle = DisplayFontStyle.DIGITAL,
                animation = TextAnimationType.NONE,
                ledMatrixOverlay = true,
                neonGlow = true
            )
        ),
        QuickPreset(
            title = "Emergency",
            scenarioTag = "SOS / Help",
            config = DisplayConfig(
                text = "NEED HELP",
                textColorArgb = 0xFFFFFFFFL,
                backgroundColorArgb = 0xFFD90429L,
                animation = TextAnimationType.BLINK,
                animationSpeed = 1.5f,
                allCaps = true,
                neonGlow = false,
                peakBrightness30s = true
            )
        ),
        QuickPreset(
            title = "Credits",
            scenarioTag = "Outro / Notice",
            config = DisplayConfig(
                text = "THANK YOU\nFOR WATCHING",
                textColorArgb = 0xFFFFFFFFL,
                backgroundColorArgb = 0xFF000000L,
                fontStyle = DisplayFontStyle.CLASSIC_SERIF,
                animation = TextAnimationType.SCROLL_UP,
                animationSpeed = 0.6f,
                neonGlow = false
            )
        )
    )
}
