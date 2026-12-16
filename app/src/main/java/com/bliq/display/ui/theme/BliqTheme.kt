package com.bliq.display.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val BliqDarkColorScheme = darkColorScheme(
    primary = Color(0xFF00F5D4),
    onPrimary = Color(0xFF00201A),
    primaryContainer = Color(0xFF063B34),
    onPrimaryContainer = Color(0xFFA6FFF0),
    secondary = Color(0xFF8B5CF6),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFF281D52),
    onSecondaryContainer = Color(0xFFE9DDFF),
    tertiary = Color(0xFFFFD60A),
    onTertiary = Color(0xFF261E00),
    background = Color(0xFF070B14),
    onBackground = Color(0xFFF1F5F9),
    surface = Color(0xFF101728),
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF19233C),
    onSurfaceVariant = Color(0xFF94A3B8),
    outline = Color(0xFF2D3B59),
    outlineVariant = Color(0xFF1F2B44),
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
