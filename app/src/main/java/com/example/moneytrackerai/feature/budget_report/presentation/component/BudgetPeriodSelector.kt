package com.example.moneytrackerai.feature.budget_report.presentation.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtShapes
import com.example.moneytrackerai.core.designsystem.MtSpacing
import com.example.moneytrackerai.core.designsystem.MtTypography

@Composable
fun BudgetPeriodSelector(
    periodLabel: String,
    onPreviousMonthClick: () -> Unit,
    onNextMonthClick: () -> Unit,
    onPeriodClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            shape = MtShapes.pill,
            color = MtColors.SurfaceCardAlt.copy(alpha = 0.7f),
            border = BorderStroke(1.dp, MtColors.Stroke.copy(alpha = 0.38f)),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = MtSpacing.sm, vertical = MtSpacing.xs),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm),
            ) {
                PeriodArrowButton(text = "<", onClick = onPreviousMonthClick)
                Surface(
                    onClick = onPeriodClick,
                    shape = MtShapes.pill,
                    color = MtColors.Transparent,
                ) {
                    Text(
                        text = "[ ]  $periodLabel",
                        color = MtColors.TextPrimary,
                        style = MtTypography.button,
                        modifier = Modifier.padding(horizontal = MtSpacing.sm, vertical = MtSpacing.xs),
                    )
                }
                PeriodArrowButton(text = ">", onClick = onNextMonthClick)
            }
        }
    }
}

@Composable
private fun PeriodArrowButton(
    text: String,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = MtShapes.pill,
        color = MtColors.Transparent,
    ) {
        Text(
            text = text,
            color = MtColors.TextSecondary,
            style = MtTypography.button,
            modifier = Modifier.padding(horizontal = MtSpacing.xs, vertical = MtSpacing.xs),
        )
    }
}
