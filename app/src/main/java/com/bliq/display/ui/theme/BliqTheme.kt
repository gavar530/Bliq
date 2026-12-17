package com.bliq.display.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class AppThemeMode(val label: String) {
    DARK("Dark"),
    LIGHT("Light");

    companion object {
        fun fromNameSafe(name: String?): AppThemeMode =
            entries.firstOrNull { it.name == name } ?: DARK
    }
}

data class GlassTokens(
    val isDark: Boolean,
    val panelFill: Color,
    val panelElevatedFill: Color,
    val panelBorder: Color,
    val panelBorderAccent: Color,
    val backdropColors: List<Color>,
    val orbPrimary: Color,
    val orbSecondary: Color,
    val pillFill: Color,
    val stageFrameBorder: Color
)

private val DarkGlassTokens = GlassTokens(
    isDark = true,
    panelFill = Color(0xCC111524),
    panelElevatedFill = Color(0xE0181E33),
    panelBorder = Color(0x28FFFFFF),
    panelBorderAccent = Color(0x706E9CFF),
    backdropColors = listOf(
        Color(0xFF06080F),
        Color(0xFF0C1122),
        Color(0xFF100E1F)
    ),
    orbPrimary = Color(0x285E9BFF),
    orbSecondary = Color(0x22E585B6),
    pillFill = Color(0x99161C2E),
    stageFrameBorder = Color(0x33FFFFFF)
)

private val LightGlassTokens = GlassTokens(
    isDark = false,
    panelFill = Color(0xB8FFFFFF),
    panelElevatedFill = Color(0xDCFFFFFF),
    panelBorder = Color(0xD9FFFFFF),
    panelBorderAccent = Color(0x803B82F6),
    // Crisp white infused with soft light sky blue and delicate blush pink
    backdropColors = listOf(
        Color(0xFFF6FAFF),
        Color(0xFFE6F3FF),
        Color(0xFFFCEBF5),
        Color(0xFFF3F8FF)
    ),
    orbPrimary = Color(0x4593C5FD),   // Soft light sky glow
    orbSecondary = Color(0x40F9A8D4), // Soft light pink glow
    pillFill = Color(0xCCFFFFFF),
    stageFrameBorder = Color(0x80CBD5E1)
)

val LocalGlassTokens = staticCompositionLocalOf { DarkGlassTokens }

private val BliqDarkColorScheme = darkColorScheme(
    primary = Color(0xFF6EA8FE),          // Electric Sapphire
    onPrimary = Color(0xFF061630),
    primaryContainer = Color(0xFF1A2B4C),
    onPrimaryContainer = Color(0xFFD8E6FF),
    secondary = Color(0xFFE88EC0),        // Soft Rose Orchid
    onSecondary = Color(0xFF2D0A1E),
    secondaryContainer = Color(0xFF3A1F36),
    onSecondaryContainer = Color(0xFFFFD8EC),
    tertiary = Color(0xFFF5C77A),         // Warm Champagne
    onTertiary = Color(0xFF2B1D00),
    background = Color(0xFF070911),
    onBackground = Color(0xFFF4F7FB),
    surface = Color(0xFF111524),
    onSurface = Color(0xFFF4F7FB),
    surfaceVariant = Color(0xFF1A2034),
    onSurfaceVariant = Color(0xFFA0AEC0),
    outline = Color(0xFF323C56),
    outlineVariant = Color(0xFF222A40),
    error = Color(0xFFFF6B7A),
    onError = Color(0xFFFFFFFF)
)

private val BliqLightColorScheme = lightColorScheme(
    primary = Color(0xFF2563EB),          // Crisp Royal Sky Blue
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDCEBFF), // Light Sky Tint
    onPrimaryContainer = Color(0xFF0E2C66),
    secondary = Color(0xFFDB4D8E),        // Modern Rose Pink
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFCE1EE), // Light Blush Pink
    onSecondaryContainer = Color(0xFF5D1336),
    tertiary = Color(0xFFD97706),
    onTertiary = Color(0xFFFFFFFF),
    background = Color(0xFFF5F9FF),
    onBackground = Color(0xFF0F172A),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFEFF5FF),
    onSurfaceVariant = Color(0xFF475569),
    outline = Color(0xFFCBD5E1),
    outlineVariant = Color(0xFFE2E8F0),
    error = Color(0xFFE11D48),
    onError = Color(0xFFFFFFFF)
)

@Composable
fun BliqTheme(
    themeMode: AppThemeMode = AppThemeMode.DARK,
    content: @Composable () -> Unit
) {
    val isDark = themeMode == AppThemeMode.DARK
    val colorScheme = if (isDark) BliqDarkColorScheme else BliqLightColorScheme
    val glassTokens = if (isDark) DarkGlassTokens else LightGlassTokens

    CompositionLocalProvider(LocalGlassTokens provides glassTokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content
        )
    }
}

/**
 * Full-bleed ambient glass backdrop.
 * Dark mode: Obsidian velvet with subtle sapphire & orchid light orbs.
 * Light mode: Pure white blended with soft light sky blue and delicate blush pink.
 */
@Composable
fun BliqGlassBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val glass = LocalGlassTokens.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = glass.backdropColors,
                    start = Offset(0f, 0f),
                    end = Offset(1000f, 2200f)
                )
            )
            .background(
                Brush.radialGradient(
                    colors = listOf(glass.orbPrimary, Color.Transparent),
                    center = Offset(180f, 160f),
                    radius = 780f
                )
            )
            .background(
                Brush.radialGradient(
                    colors = listOf(glass.orbSecondary, Color.Transparent),
                    center = Offset(920f, 1100f),
                    radius = 860f
                )
            ),
        content = content
    )
}

/** Frosted translucent glass card modifier with luminous hairline border. */
@Composable
fun Modifier.glassPanel(
    shape: Shape = RoundedCornerShape(22.dp),
    elevated: Boolean = false,
    highlighted: Boolean = false,
    borderWidth: Dp = if (highlighted) 1.5.dp else 1.dp
): Modifier {
    val glass = LocalGlassTokens.current
    val fill = if (elevated) glass.panelElevatedFill else glass.panelFill
    val borderBrush = if (highlighted) {
        Brush.linearGradient(
            listOf(
                glass.panelBorderAccent,
                MaterialTheme.colorScheme.secondary.copy(alpha = 0.65f)
            )
        )
    } else {
        Brush.linearGradient(
            listOf(
                glass.panelBorder,
                glass.panelBorder.copy(alpha = 0.25f)
            )
        )
    }
    return this
        .clip(shape)
        .background(fill)
        .border(borderWidth, borderBrush, shape)
}
