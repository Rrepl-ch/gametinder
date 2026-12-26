package com.gametinder.app.presentation.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

object GameTinderColors {
    val Background = Color(0xFF0B0814)
    val Surface = Color(0xFF140F22)
    val SurfaceElevated = Color(0xFF1E1731)
    val SurfaceHigh = Color(0xFF281F40)
    val Outline = Color(0xFF332852)

    val FlameOrange = Color(0xFFFF6B35)
    val FlameCoral = Color(0xFFFF4D5A)
    val FlameMagenta = Color(0xFFFF2E7E)
    val ElectricCyan = Color(0xFF00E5FF)

    val LikeGreen = Color(0xFF00E676)
    val SkipRed = Color(0xFFFF476F)
    val UndoGold = Color(0xFFFFB800)

    val TextPrimary = Color(0xFFF6F4FF)
    val TextSecondary = Color(0xFFB3ABC9)
    val TextMuted = Color(0xFF7D7496)

    val BrandGradient = Brush.linearGradient(
        colors = listOf(FlameOrange, FlameCoral, FlameMagenta)
    )

    val CardBottomScrim = Brush.verticalGradient(
        colors = listOf(
            Color.Transparent,
            Color(0x550B0814),
            Color(0xCC0B0814),
            Color(0xFA0B0814)
        )
    )

    val CardTopScrim = Brush.verticalGradient(
        colors = listOf(
            Color(0xBB0B0814),
            Color.Transparent
        )
    )
}
