package com.example.moneytrackerai.feature.home.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtShapes
import com.example.moneytrackerai.core.designsystem.MtSpacing
import com.example.moneytrackerai.core.designsystem.MtTypography

@Composable
fun SpendingLocationMapPreview(
    onViewFullMapClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(MtSpacing.md),
    ) {
        HomeSectionHeader(title = stringResource(id = R.string.home_spending_locations))
        Box(
            modifier = Modifier
                .padding(horizontal = MtSpacing.xl)
                .fillMaxWidth()
                .height(148.dp)
                .clip(MtShapes.card)
                .background(
                    Brush.linearGradient(
                        listOf(
                            MtColors.SurfaceCardAlt,
                            MtColors.AccentBlue.copy(alpha = 0.32f),
                            MtColors.Primary.copy(alpha = 0.28f),
                        ),
                    ),
                )
                .border(1.dp, MtColors.Stroke, MtShapes.card)
                .clickable(onClick = onViewFullMapClick)
                .padding(MtSpacing.md),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(MtShapes.large)
                    .background(MtColors.Background.copy(alpha = 0.34f)),
            ) {
                MapLine(modifier = Modifier.align(Alignment.Center))
                MapPin(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(x = 48.dp, y = 24.dp),
                    color = MtColors.SecondaryAccent,
                )
                MapPin(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .offset(x = (-58).dp, y = 8.dp),
                    color = MtColors.Primary,
                )
                MapPin(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .offset(x = (-24).dp, y = (-22).dp),
                    color = MtColors.Success,
                )
            }
            Text(
                text = stringResource(id = R.string.home_view_full_map),
                color = MtColors.TextPrimary,
                style = MtTypography.caption.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .clip(MtShapes.pill)
                    .background(MtColors.SurfaceCardAlt.copy(alpha = 0.74f))
                    .padding(horizontal = MtSpacing.md, vertical = MtSpacing.xs),
            )
        }
    }
}

@Composable
private fun MapLine(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth(0.72f)
            .height(3.dp)
            .clip(MtShapes.pill)
            .background(MtColors.White.copy(alpha = 0.14f)),
    )
}

@Composable
private fun MapPin(
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(20.dp)
            .clip(MtShapes.pill)
            .background(color.copy(alpha = 0.18f)),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .clip(MtShapes.pill)
                .background(color),
        )
    }
}
