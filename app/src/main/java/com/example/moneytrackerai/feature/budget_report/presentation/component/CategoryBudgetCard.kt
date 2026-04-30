package com.example.moneytrackerai.feature.budget_report.presentation.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtShapes
import com.example.moneytrackerai.core.designsystem.MtSpacing
import com.example.moneytrackerai.core.designsystem.MtTypography
import com.example.moneytrackerai.feature.budget_report.domain.model.BudgetStatus
import com.example.moneytrackerai.feature.budget_report.presentation.CategoryBudgetUiModel
import com.example.moneytrackerai.shared.component.CategoryIconView
import kotlinx.coroutines.delay

@Composable
fun CategoryBudgetSectionHeader(
    onSeeAllClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.budget_category_budgets),
            style = MtTypography.titleMedium,
            color = MtColors.TextPrimary,
            modifier = Modifier.weight(1f),
        )
        Surface(
            onClick = onSeeAllClick,
            shape = MtShapes.pill,
            color = MtColors.Transparent,
        ) {
            Text(
                text = stringResource(R.string.budget_see_all),
                style = MtTypography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                color = MtColors.Primary,
                modifier = Modifier.padding(horizontal = MtSpacing.sm, vertical = MtSpacing.xs),
            )
        }
    }
}

@Composable
fun CategoryBudgetCard(
    budget: CategoryBudgetUiModel,
    animationDelayMillis: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(animationDelayMillis.toLong())
        visible = true
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(260)) + slideInVertically(tween(280)) { it / 8 },
    ) {
        CategoryBudgetCardContent(
            budget = budget,
            onClick = onClick,
            modifier = modifier,
        )
    }
}

@Composable
private fun CategoryBudgetCardContent(
    budget: CategoryBudgetUiModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val statusColor = budget.status.statusColor()
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.985f else 1f,
        animationSpec = tween(durationMillis = 120),
        label = "categoryBudgetCardScale",
    )

    Surface(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .scale(scale),
        shape = MtShapes.card,
        color = MtColors.SurfaceCardAlt.copy(alpha = 0.82f),
        border = BorderStroke(1.dp, MtColors.Stroke.copy(alpha = 0.46f)),
        interactionSource = interactionSource,
    ) {
        Column(
            modifier = Modifier.padding(MtSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(MtSpacing.md),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(MtSpacing.md),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CategoryIconView(
                    iconKey = budget.iconKey,
                    size = 58.dp,
                    backgroundColor = statusColor.copy(alpha = 0.16f),
                    accentColor = statusColor,
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = budget.name,
                        style = MtTypography.titleMedium,
                        color = MtColors.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = stringResource(
                            R.string.budget_spent_of,
                            budget.spentAmount,
                            budget.budgetAmount,
                        ),
                        style = MtTypography.caption,
                        color = MtColors.TextSecondary,
                        maxLines = 1,
                    )
                }
                BudgetStatusBadge(
                    status = budget.status,
                    color = statusColor,
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (budget.isExceeded) {
                        stringResource(R.string.budget_over_by, budget.exceededAmount)
                    } else {
                        stringResource(R.string.budget_left_amount, budget.remainingAmount)
                    },
                    style = MtTypography.bodySmall.copy(fontWeight = FontWeight.Bold),
                    color = if (budget.isExceeded) MtColors.Danger else MtColors.TextSecondary,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "${budget.progressPercent}%",
                    style = MtTypography.bodySmall.copy(fontWeight = FontWeight.Bold),
                    color = statusColor,
                )
            }
            BudgetProgressBar(
                progress = budget.progress,
                color = statusColor,
            )
        }
    }
}

@Composable
private fun BudgetStatusBadge(
    status: BudgetStatus,
    color: Color,
) {
    Surface(
        shape = MtShapes.pill,
        color = color.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.76f)),
    ) {
        Text(
            text = when (status) {
                BudgetStatus.OnTrack -> stringResource(R.string.budget_status_on_track)
                BudgetStatus.NearLimit -> stringResource(R.string.budget_status_near_limit)
                BudgetStatus.OverBudget -> stringResource(R.string.budget_status_over_budget)
            },
            style = MtTypography.smallCaption.copy(fontWeight = FontWeight.Bold),
            color = color,
            modifier = Modifier.padding(horizontal = MtSpacing.sm, vertical = MtSpacing.xs),
        )
    }
}

@Composable
private fun BudgetProgressBar(
    progress: Float,
    color: Color,
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 650),
        label = "categoryBudgetProgress",
    )
    val trackColor by animateColorAsState(
        targetValue = MtColors.Muted.copy(alpha = 0.7f),
        label = "categoryBudgetTrackColor",
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(7.dp)
            .clip(MtShapes.pill)
            .background(trackColor),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(animatedProgress)
                .height(7.dp)
                .clip(MtShapes.pill)
                .background(color),
        )
    }
}

private fun BudgetStatus.statusColor(): Color {
    return when (this) {
        BudgetStatus.OnTrack -> MtColors.Success
        BudgetStatus.NearLimit -> MtColors.Warning
        BudgetStatus.OverBudget -> MtColors.Danger
    }
}
