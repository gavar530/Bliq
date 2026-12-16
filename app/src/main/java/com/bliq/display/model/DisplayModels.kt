package com.bliq.display.model

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

enum class TextAnimationType(val label: String, val useCaseHint: String) {
    NONE("Static", "Zero battery drain • Best for numbers & signs"),
    MARQUEE_LEFT("Scroll Left", "Classic LED banner for long messages"),
    MARQUEE_RIGHT("Scroll Right", "Reverse ticker scroll"),
    BOUNCE("Bounce", "Playful hop for parties & greetings"),
    PULSE("Pulse", "Smooth heartbeat glow to grab attention"),
    BLINK("Blink", "High-alert flashing text"),
    WAVE("Wave", "Concert & crowd wave effect"),
    TYPEWRITER("Typewriter", "Dramatic letter-by-letter reveal"),
    RAINBOW("Rainbow", "Cycling RGB neon colors"),
    SCROLL_UP("Scroll Up", "Movie credits & announcements"),
    SCROLL_DOWN("Scroll Down", "Top-down waterfall reveal"),
    SHAKE("Shake", "Urgent attention-grabbing vibration"),
    ZOOM("Zoom In", "Big reveal entrance"),
    FADE("Fade", "Calm, ambient breathing text"),
    DISCO("Disco BG", "Party strobe background");

    companion object {
        fun fromNameSafe(name: String?): TextAnimationType =
            entries.firstOrNull { it.name == name } ?: NONE
    }
}

enum class BackgroundStyleType(val label: String, val useCaseHint: String) {
    SOLID("Solid", "Clean & crisp; #000000 saves OLED battery"),
    GRADIENT("Gradient", "Rich two-tone studio backdrop"),
    STROBE("Flash", "High-visibility emergency / party strobe");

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

enum class ScreenOrientationMode(val label: String) {
    AUTO("Auto"),
    LANDSCAPE("Landscape"),
    PORTRAIT("Portrait");

    companion object {
        fun fromNameSafe(name: String?): ScreenOrientationMode =
            entries.firstOrNull { it.name == name } ?: AUTO
    }
}

enum class GradientPreset(
    val label: String,
    val startArgb: Long,
    val endArgb: Long
) {
    MIDNIGHT("Midnight", 0xFF0B0F1AL, 0xFF1E1B4BL),
    CYBER("Cyber", 0xFF0F2027L, 0xFF2C5364L),
    SUNSET("Sunset", 0xFFFF512FL, 0xFFDD2476L),
    EMERALD("Emerald", 0xFF093028L, 0xFF237A57L),
    ROYAL("Royal", 0xFF141E30L, 0xFF243B55L),
    LAVA("Lava", 0xFF4A0000L, 0xFFB31217L),
    VIOLET("Violet", 0xFF2E0249L, 0xFF570A57L),
    GOLD("Gold", 0xFF2C2206L, 0xFF8C6D1FL),
    OCEAN("Ocean", 0xFF0575E6L, 0xFF021B79L),
    AURORA("Aurora", 0xFF1A2980L, 0xFF26D0CEL),
    CANDY("Candy", 0xFFEC008CL, 0xFFFC6767L),
    FIRE("Fire", 0xFFF12711L, 0xFFF5AF19L),
    MINT("Mint", 0xFF11998EL, 0xFF38EF7DL),
    STEEL("Steel", 0xFF232526L, 0xFF414345L);

    companion object {
        fun fromNameSafe(name: String?): GradientPreset =
            entries.firstOrNull { it.name == name } ?: MIDNIGHT
    }
}

enum class BatteryImpact(val label: String) {
    ULTRA_LOW("Ultra-Low OLED"),
    BALANCED("Balanced"),
    HIGH("High Power")
}

data class DisplayConfig(
    val text: String = "HELLO 2026",
    val textColorArgb: Long = 0xFF00F5D4L,
    val backgroundColorArgb: Long = 0xFF0B0F1AL,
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
    val orientationMode: ScreenOrientationMode = ScreenOrientationMode.AUTO,
    val brightnessBoost: Float = -1f, // -1f means use system default
    val touchLockInFullScreen: Boolean = false,
    val oledBatterySaver: Boolean = false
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

    fun readabilityBadge(): String {
        val ratio = contrastRatio()
        val formatted = String.format(java.util.Locale.US, "%.1f", ratio)
        return when {
            ratio >= 7.0f -> "Ultra Clear ($formatted:1)"
            ratio >= 4.5f -> "Good ($formatted:1)"
            else -> "Low Contrast ($formatted:1)"
        }
    }

    fun batteryImpact(): BatteryImpact = when {
        animation == TextAnimationType.NONE &&
            backgroundStyle == BackgroundStyleType.SOLID &&
            (oledBatterySaver || (backgroundColorArgb and 0xFFFFFFL) == 0L) -> BatteryImpact.ULTRA_LOW
        animation == TextAnimationType.DISCO ||
            backgroundStyle == BackgroundStyleType.STROBE -> BatteryImpact.HIGH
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

        val TEXT_COLOR_PRESETS: List<Long> = listOf(
            0xFF00F5D4L, // Neon Cyan
            0xFFFFFFFFL, // Pure White
            0xFFFFD60AL, // Electric Yellow
            0xFFFF2A85L, // Hot Pink
            0xFF39FF14L, // Matrix Green
            0xFFFF6B00L, // Vivid Orange
            0xFF3A86FFL, // Electric Blue
            0xFF9B5DE5L, // Neon Violet
            0xFFFF3B30L, // Signal Red
            0xFF000000L, // Pure Black
            0xFF72EFDDL, // Mint
            0xFFFFB703L, // Amber
            0xFFFF7EB6L, // Soft Pink
            0xFF00B4D8L, // Sky Blue
            0xFFB5FF3AL, // Lime
            0xFFFF6F61L  // Coral
        )

        val BG_COLOR_PRESETS: List<Long> = listOf(
            0xFF0B0F1AL, // Obsidian
            0xFF000000L, // Pure Black (OLED Saver)
            0xFF141B2DL, // Deep Navy
            0xFF1B0B2EL, // Deep Purple
            0xFF051F14L, // Dark Forest
            0xFF2B0707L, // Deep Crimson
            0xFFFFFFFFL, // Pure White
            0xFFFFD60AL, // Warning Yellow
            0xFF003566L, // Royal Blue
            0xFF1E293BL, // Slate
            0xFF3B0764L, // Rich Violet
            0xFFD90429L, // Alert Red
            0xFF111827L, // Charcoal
            0xFF14532DL, // Forest Green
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
            title = "Neon Sign",
            scenarioTag = "Shop / Cafe",
            config = DisplayConfig(
                text = "OPEN NOW",
                textColorArgb = 0xFF00F5D4L,
                backgroundColorArgb = 0xFF0B0F1AL,
                animation = TextAnimationType.PULSE,
                neonGlow = true,
                ledMatrixOverlay = true,
                neonBorder = true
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
                textColorArgb = 0xFFFF2A85L,
                backgroundColorArgb = 0xFF0B0F1AL,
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
                textColorArgb = 0xFF39FF14L,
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
                textColorArgb = 0xFF39FF14L,
                backgroundStyle = BackgroundStyleType.GRADIENT,
                gradientPreset = GradientPreset.VIOLET,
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
                textColorArgb = 0xFF39FF14L,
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
                neonGlow = false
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
