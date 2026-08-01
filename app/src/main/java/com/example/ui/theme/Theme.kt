package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = CyberPurple,
    secondary = CyberPink,
    tertiary = CyberCyan,
    background = ObsidianDarkBg,
    surface = ObsidianSurface,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.Black,
    onBackground = Color(0xFFF1F5F9), // slate-100
    onSurface = Color(0xFFF1F5F9), // slate-100
    surfaceVariant = ObsidianCard, // bg-white/5
    onSurfaceVariant = Color(0xFF94A3B8) // slate-400
)

private val LightColorScheme = lightColorScheme(
    primary = CyberPurple,
    secondary = CyberPink,
    tertiary = CyberCyan,
    background = HologramLightBg,
    surface = HologramSurface,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.Black,
    onBackground = Color(0xFF15141F),
    onSurface = Color(0xFF15141F),
    surfaceVariant = Color(0xFFE6E4F0),
    onSurfaceVariant = Color(0xFF5D597A)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
