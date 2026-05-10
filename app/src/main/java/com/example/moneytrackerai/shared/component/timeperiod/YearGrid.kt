package com.example.moneytrackerai.shared.component.timeperiod

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.core.designsystem.MoneyTrackerTypography
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtShapes
import com.example.moneytrackerai.core.designsystem.MtSpacing

@Composable
internal fun YearGrid(
    selectedYear: Int,
    pageStartYear: Int,
    previousContentDescription: String,
    nextContentDescription: String,
    onPreviousPageClick: () -> Unit,
    onNextPageClick: () -> Unit,
    onYearClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val years = remember(pageStartYear) { (pageStartYear until pageStartYear + 12).toList() }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MtShapes.card,
        color = MtColors.SurfaceCardAlt.copy(alpha = 0.76f),
        border = BorderStroke(1.dp, MtColors.Stroke.copy(alpha = 0.42f)),
    ) {
        Column(
            modifier = Modifier.padding(MtSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(MtSpacing.sm),
        ) {
            TimePeriodNavigationHeader(
                title = "$pageStartYear - ${pageStartYear + 11}",
                previousContentDescription = previousContentDescription,
                nextContentDescription = nextContentDescription,
                onPreviousClick = onPreviousPageClick,
                onNextClick = onNextPageClick,
            )
            years.chunked(3).forEach { rowYears ->
                Row(horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm)) {
                    rowYears.forEach { year ->
                        YearCard(
                            year = year,
                            selected = selectedYear == year,
                            onClick = { onYearClick(year) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun YearCard(
    year: Int,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = tween(durationMillis = 120),
        label = "yearCardScale",
    )
    val containerColor by animateColorAsState(
        targetValue = if (selected) MtColors.Primary else MtColors.SurfaceCard.copy(alpha = 0.56f),
        animationSpec = tween(durationMillis = 180),
        label = "yearCardContainer",
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) MtColors.TextPrimary else MtColors.TextSecondary,
        animationSpec = tween(durationMillis = 180),
        label = "yearCardText",
    )

    Surface(
        onClick = onClick,
        modifier = modifier
            .height(50.dp)
            .scale(scale)
            .semantics { this.selected = selected },
        shape = MtShapes.large,
        color = containerColor,
        interactionSource = interactionSource,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = year.toString(),
                style = MoneyTrackerTypography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                color = textColor,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
        }
    }
}
