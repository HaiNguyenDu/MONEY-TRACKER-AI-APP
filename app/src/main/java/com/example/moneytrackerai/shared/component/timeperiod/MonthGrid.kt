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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.core.designsystem.MoneyTrackerTypography
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtShapes
import com.example.moneytrackerai.core.designsystem.MtSpacing
import java.util.Locale

@Composable
internal fun MonthGrid(
    year: Int,
    selectedMonth: Int?,
    showAmounts: Boolean,
    locale: Locale,
    previousContentDescription: String,
    nextContentDescription: String,
    onPreviousYearClick: () -> Unit,
    onNextYearClick: () -> Unit,
    onMonthClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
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
                title = year.toString(),
                previousContentDescription = previousContentDescription,
                nextContentDescription = nextContentDescription,
                onPreviousClick = onPreviousYearClick,
                onNextClick = onNextYearClick,
            )
            (1..12).chunked(3).forEach { rowMonths ->
                Row(horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm)) {
                    rowMonths.forEach { month ->
                        MonthCard(
                            month = month,
                            selected = selectedMonth == month,
                            showAmount = showAmounts,
                            locale = locale,
                            onClick = { onMonthClick(month) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MonthCard(
    month: Int,
    selected: Boolean,
    showAmount: Boolean,
    locale: Locale,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = tween(durationMillis = 120),
        label = "monthCardScale",
    )
    val containerColor by animateColorAsState(
        targetValue = if (selected) MtColors.Primary else MtColors.SurfaceCard.copy(alpha = 0.56f),
        animationSpec = tween(durationMillis = 180),
        label = "monthCardContainer",
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) MtColors.TextPrimary else MtColors.TextSecondary,
        animationSpec = tween(durationMillis = 180),
        label = "monthCardText",
    )

    Surface(
        onClick = onClick,
        modifier = modifier
            .height(58.dp)
            .scale(scale)
            .semantics { this.selected = selected },
        shape = MtShapes.large,
        color = containerColor,
        interactionSource = interactionSource,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = MtSpacing.xs, vertical = MtSpacing.xs),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = monthName(month, locale, short = true),
                style = MoneyTrackerTypography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                color = textColor,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
            val amount = mockMonthAmount(month)
            Text(
                text = if (showAmount && amount != null && !selected) amount.label else "",
                style = MoneyTrackerTypography.smallCaption,
                color = amount?.color ?: Color.Transparent,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
        }
    }
}

private data class MonthAmount(
    val label: String,
    val color: Color,
)

private fun mockMonthAmount(month: Int): MonthAmount? {
    return when (month) {
        1, 4, 7, 10 -> MonthAmount("+4.8k", MtColors.Success)
        3, 5, 9, 11 -> MonthAmount("-2.3k", MtColors.SecondaryAccent)
        else -> null
    }
}
