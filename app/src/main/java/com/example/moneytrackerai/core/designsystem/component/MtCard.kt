package com.example.moneytrackerai.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card as MaterialCard
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtGradient
import com.example.moneytrackerai.core.designsystem.MtShapes
import com.example.moneytrackerai.core.designsystem.MtSpacing

@Composable
fun MtCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MtColors.SurfaceCardAlt,
    border: BorderStroke? = BorderStroke(1.dp, MtColors.Stroke),
    contentPadding: PaddingValues = PaddingValues(MtSpacing.md),
    content: @Composable () -> Unit,
) {
    MaterialCard(
        modifier = modifier,
        shape = MtShapes.card,
        border = border,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Box(modifier = Modifier.padding(contentPadding)) {
            content()
        }
    }
}

@Composable
fun MtGradientCard(
    modifier: Modifier = Modifier,
    brush: Brush = MtGradient.card,
    borderColor: Color = MtColors.Stroke,
    contentPadding: PaddingValues = PaddingValues(MtSpacing.lg),
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .clip(MtShapes.card)
            .background(brush)
            .border(1.dp, borderColor, MtShapes.card)
            .padding(contentPadding),
    ) {
        content()
    }
}
