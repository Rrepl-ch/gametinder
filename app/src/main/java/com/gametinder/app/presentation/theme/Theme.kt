package com.gametinder.app.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = GameTinderColors.FlameCoral,
    onPrimary = GameTinderColors.TextPrimary,
    primaryContainer = Color(0xFF4A182B),
    onPrimaryContainer = Color(0xFFFFD9DF),
    secondary = GameTinderColors.ElectricCyan,
    onSecondary = GameTinderColors.Background,
    secondaryContainer = Color(0xFF0A3642),
    onSecondaryContainer = Color(0xFFB5F6FF),
    tertiary = GameTinderColors.UndoGold,
    onTertiary = GameTinderColors.Background,
    background = GameTinderColors.Background,
    onBackground = GameTinderColors.TextPrimary,
    surface = GameTinderColors.Surface,
    onSurface = GameTinderColors.TextPrimary,
    surfaceVariant = GameTinderColors.SurfaceElevated,
    onSurfaceVariant = GameTinderColors.TextSecondary,
    outline = GameTinderColors.Outline,
    error = GameTinderColors.SkipRed,
    onError = GameTinderColors.TextPrimary
)

@Composable
fun GameTinderTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = GameTinderTypography,
        content = content
    )
}

private fun Color(hex: Long): androidx.compose.ui.graphics.Color =
    androidx.compose.ui.graphics.Color(hex)
