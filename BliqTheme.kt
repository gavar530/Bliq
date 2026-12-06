package com.bliq.display.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val BliqDarkColorScheme = darkColorScheme(
    primary = Color(0xFF00F5D4),
    onPrimary = Color(0xFF00201A),
    primaryContainer = Color(0xFF004F43),
    onPrimaryContainer = Color(0xFF9DFCE9),
    secondary = Color(0xFF7B61FF),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFF2E2266),
    onSecondaryContainer = Color(0xFFE4DFFF),
    tertiary = Color(0xFFFFD60A),
    onTertiary = Color(0xFF261E00),
    background = Color(0xFF0B0F1A),
    onBackground = Color(0xFFF1F5F9),
    surface = Color(0xFF13192B),
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF1E263D),
    onSurfaceVariant = Color(0xFF94A3B8),
    outline = Color(0xFF334155),
    error = Color(0xFFFF5A5F),
    onError = Color(0xFFFFFFFF)
)

@Composable
fun BliqTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = BliqDarkColorScheme,
        content = content
    )
}
