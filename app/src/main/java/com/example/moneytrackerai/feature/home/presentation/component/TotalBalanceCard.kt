package com.example.moneytrackerai.feature.home.presentation.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtShapes
import com.example.moneytrackerai.core.designsystem.MtSpacing
import com.example.moneytrackerai.core.designsystem.MtTypography
import com.example.moneytrackerai.feature.home.presentation.HomeTimeframe

@Composable
fun TotalBalanceCard(
    totalBalance: String,
    income: String,
    expense: String,
    selectedTimeframe: HomeTimeframe,
    monthLabel: String,
    onTimeframeSelected: (HomeTimeframe) -> Unit,
    onMonthClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val balanceTextStyle = when {
        totalBalance.length > 18 -> MtTypography.heading2
        totalBalance.length > 12 -> MtTypography.heading1
        else -> MtTypography.displayLarge
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(MtShapes.card)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        MtColors.SurfaceCard.copy(alpha = 0.96f),
                        MtColors.Primary.copy(alpha = 0.48f),
                        MtColors.AccentBlue.copy(alpha = 0.34f),
                    ),
                ),
            )
            .border(1.dp, MtColors.White.copy(alpha = 0.12f), MtShapes.card)
            .padding(MtSpacing.lg),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(MtSpacing.md)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm),
            ) {
                Text(
                    text = stringResource(id = R.string.home_total_balance),
                    color = MtColors.TextSecondary,
                    style = MtTypography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    modifier = Modifier.weight(1f),
                )
                TimeframeSelector(
                    selectedTimeframe = selectedTimeframe,
                    onTimeframeSelected = onTimeframeSelected,
                )
            }
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(MtSpacing.sm),
            ) {
                Text(
                    text = totalBalance,
                    color = MtColors.TextPrimary,
                    style = balanceTextStyle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (selectedTimeframe == HomeTimeframe.Month) {
                    Text(
                        text = monthLabel,
                        color = MtColors.TextPrimary,
                        style = MtTypography.smallCaption.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier
                            .align(Alignment.End)
                            .clip(MtShapes.pill)
                            .background(MtColors.SurfaceCardAlt.copy(alpha = 0.58f))
                            .clickable(onClick = onMonthClick)
                            .padding(horizontal = MtSpacing.sm, vertical = MtSpacing.xs),
                    )
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(MtColors.White.copy(alpha = 0.1f)),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BalanceMetric(
                    label = stringResource(id = R.string.home_income),
                    amount = income,
                    color = MtColors.Success,
                    modifier = Modifier.weight(1f),
                )
                Box(
                    modifier = Modifier
                        .height(48.dp)
                        .width(1.dp)
                        .background(MtColors.White.copy(alpha = 0.1f)),
                )
                BalanceMetric(
                    label = stringResource(id = R.string.home_expense),
                    amount = expense,
                    color = MtColors.Danger,
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = MtSpacing.lg),
                )
            }
        }
    }
}

@Composable
private fun TimeframeSelector(
    selectedTimeframe: HomeTimeframe,
    onTimeframeSelected: (HomeTimeframe) -> Unit,
) {
    Row(
        modifier = Modifier
            .clip(MtShapes.pill)
            .background(MtColors.SurfaceCardAlt.copy(alpha = 0.56f))
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        TimeframeChip(
            label = stringResource(id = R.string.home_timeframe_week),
            selected = selectedTimeframe == HomeTimeframe.Week,
            onClick = { onTimeframeSelected(HomeTimeframe.Week) },
        )
        TimeframeChip(
            label = stringResource(id = R.string.home_timeframe_month),
            selected = selectedTimeframe == HomeTimeframe.Month,
            onClick = { onTimeframeSelected(HomeTimeframe.Month) },
        )
    }
}

@Composable
private fun TimeframeChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val background by animateColorAsState(
        targetValue = if (selected) MtColors.Primary else MtColors.Transparent,
        label = "timeframeChipBackground",
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) MtColors.TextPrimary else MtColors.TextSecondary,
        label = "timeframeChipText",
    )

    Text(
        text = label,
        color = textColor,
        style = MtTypography.smallCaption.copy(fontWeight = FontWeight.Bold),
        modifier = Modifier
            .clip(MtShapes.pill)
            .background(background)
            .clickable(onClick = onClick)
            .padding(horizontal = MtSpacing.sm, vertical = MtSpacing.xs),
    )
}

@Composable
private fun BalanceMetric(
    label: String,
    amount: String,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(MtSpacing.xs),
    ) {
        Text(
            text = label,
            color = MtColors.TextSecondary,
            style = MtTypography.bodyMedium,
        )
        Text(
            text = amount,
            color = MtColors.TextPrimary,
            style = MtTypography.titleMedium,
        )
        Spacer(
            modifier = Modifier
                .height(3.dp)
                .width(28.dp)
                .clip(MtShapes.pill)
                .background(color),
        )
    }
}
