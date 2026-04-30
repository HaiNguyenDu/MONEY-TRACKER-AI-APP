package com.example.moneytrackerai.feature.budget_report.presentation.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtShapes
import com.example.moneytrackerai.core.designsystem.MtSpacing
import com.example.moneytrackerai.core.designsystem.MtTypography

@Composable
fun BudgetStatsRow(
    spentAmount: String,
    warningCount: Int,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(MtSpacing.md),
    ) {
        BudgetStatCard(
            label = stringResource(R.string.budget_spent),
            value = spentAmount,
            icon = "+",
            accent = MtColors.SecondaryAccent,
            modifier = Modifier.weight(1f),
        )
        BudgetStatCard(
            label = stringResource(R.string.budget_warnings),
            value = pluralStringResource(
                id = R.plurals.budget_category_count,
                count = warningCount,
                warningCount,
            ),
            icon = "!",
            accent = MtColors.Danger,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun BudgetStatCard(
    label: String,
    value: String,
    icon: String,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = MtShapes.large,
        color = MtColors.SurfaceCard.copy(alpha = 0.74f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.22f)),
    ) {
        Column(
            modifier = Modifier.padding(MtSpacing.md),
            verticalArrangement = Arrangement.spacedBy(MtSpacing.xs),
        ) {
            Text(
                text = "$icon  ${label.uppercase()}",
                style = MtTypography.smallCaption.copy(fontWeight = FontWeight.Bold),
                color = accent,
            )
            Text(
                text = value,
                style = MtTypography.titleMedium,
                color = MtColors.TextPrimary,
            )
        }
    }
}
