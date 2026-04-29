package com.example.moneytrackerai.core.designsystem

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

object MtColors {
    val Background = Color(0xFF11122C)
    val SurfaceCard = Color(0xFF272A5C)
    val SurfaceCardAlt = Color(0xFF1B1D3E)
    val Primary = Color(0xFF765FFF)
    val SecondaryAccent = Color(0xFFFF5A96)
    val AccentBlue = Color(0xFF4776E6)
    val Success = Color(0xFF00E676)
    val Danger = Color(0xFFFF4B4B)
    val Warning = Color(0xFFFFB020)
    val Muted = Color(0xFF313469)
    val TextPrimary = Color(0xFFFFFFFF)
    val TextSecondary = Color(0xFFB8B9D9)
    val TextMuted = Color(0xFF8D8FB3)
    val Stroke = Color(0xFF3A3D73)
    val White = Color(0xFFFFFFFF)
    val Transparent = Color(0x00000000)
    val SurfaceCardWhiteGradient = Brush.linearGradient(
        colors = listOf(
            MtColors.SurfaceCard,
            Color.White.copy(alpha = 0.16f),
            MtColors.SurfaceCard.copy(alpha = 0.92f),
            Color.White.copy(alpha = 0.16f),
        ),
    )

    val SurfaceCardSecondaryAccentGradient = Brush.verticalGradient(
        colors = listOf(
            SurfaceCardAlt.copy(alpha = 0.96f),
            SecondaryAccent.copy(alpha = 0.28f)
        ),
    )

}
