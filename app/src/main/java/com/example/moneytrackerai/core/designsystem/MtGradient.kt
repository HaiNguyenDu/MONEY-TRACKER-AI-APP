package com.example.moneytrackerai.core.designsystem

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush

object MtGradient {
    val primary = Brush.linearGradient(
        colors = listOf(MtColors.Primary, MtColors.AccentBlue),
        start = Offset.Zero,
        end = Offset.Infinite,
    )

    val accent = Brush.linearGradient(
        colors = listOf(MtColors.Primary, MtColors.SecondaryAccent),
        start = Offset.Zero,
        end = Offset.Infinite,
    )

    val card = Brush.linearGradient(
        colors = listOf(MtColors.SurfaceCard, MtColors.SurfaceCardAlt),
        start = Offset.Zero,
        end = Offset.Infinite,
    )

    val wallet = Brush.linearGradient(
        colors = listOf(MtColors.SurfaceCard, MtColors.Primary, MtColors.AccentBlue),
        start = Offset.Zero,
        end = Offset.Infinite,
    )
}
