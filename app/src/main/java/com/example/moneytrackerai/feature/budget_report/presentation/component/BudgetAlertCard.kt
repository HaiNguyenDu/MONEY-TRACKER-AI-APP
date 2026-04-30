package com.example.moneytrackerai.feature.budget_report.presentation.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtShapes
import com.example.moneytrackerai.core.designsystem.MtSpacing
import com.example.moneytrackerai.core.designsystem.MtTypography
import com.example.moneytrackerai.feature.budget_report.presentation.CategoryBudgetUiModel
import com.example.moneytrackerai.shared.component.CategoryIconView

@Composable
fun BudgetAlertCard(
    budget: CategoryBudgetUiModel,
    onReviewSpendingClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.985f else 1f,
        animationSpec = tween(durationMillis = 120),
        label = "budgetAlertScale",
    )

    Surface(
        onClick = onReviewSpendingClick,
        modifier = modifier
            .fillMaxWidth()
            .scale(scale),
        shape = MtShapes.card,
        color = MtColors.SurfaceCard.copy(alpha = 0.28f),
        border = BorderStroke(1.dp, MtColors.Danger.copy(alpha = 0.6f)),
        interactionSource = interactionSource,
    ) {
        Row(
            modifier = Modifier.padding(MtSpacing.lg),
            horizontalArrangement = Arrangement.spacedBy(MtSpacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CategoryIconView(
                iconKey = budget.iconKey,
                size = 56.dp,
                backgroundColor = MtColors.Danger.copy(alpha = 0.18f),
                accentColor = MtColors.Danger,
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(MtSpacing.xs),
            ) {
                Text(
                    text = stringResource(R.string.budget_alert),
                    style = MtTypography.button,
                    color = MtColors.TextPrimary,
                )
                Text(
                    text = stringResource(
                        R.string.budget_alert_message,
                        budget.name,
                        budget.exceededAmount,
                    ),
                    style = MtTypography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = MtColors.TextPrimary,
                )
                Text(
                    text = stringResource(R.string.budget_review_spending),
                    style = MtTypography.bodySmall.copy(fontWeight = FontWeight.Bold),
                    color = MtColors.Danger,
                )
            }
        }
    }
}
