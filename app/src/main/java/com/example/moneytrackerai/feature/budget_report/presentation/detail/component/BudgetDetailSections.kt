package com.example.moneytrackerai.feature.budget_report.presentation.detail.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Wallet
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.common.result.AppError
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtShapes
import com.example.moneytrackerai.core.designsystem.MtSpacing
import com.example.moneytrackerai.core.designsystem.MtTypography
import com.example.moneytrackerai.core.designsystem.component.MtGhostButton
import com.example.moneytrackerai.core.designsystem.component.MtOutlinedButton
import com.example.moneytrackerai.core.designsystem.component.MtPrimaryButton
import com.example.moneytrackerai.feature.budget_report.presentation.detail.BudgetDetailUiModel
import com.example.moneytrackerai.feature.budget_report.presentation.detail.BudgetScopeUi
import com.example.moneytrackerai.feature.budget_report.presentation.detail.BudgetStatusUi
import com.example.moneytrackerai.feature.budget_report.presentation.detail.BudgetTransactionUiModel
import com.example.moneytrackerai.shared.component.CategoryIconView
import com.example.moneytrackerai.shared.component.localizedMessage

@Composable
internal fun BudgetHeroCard(
    budget: BudgetDetailUiModel,
    modifier: Modifier = Modifier,
) {
    val accent = budget.status.accentColor()
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = MtColors.SurfaceCard.copy(alpha = 0.34f),
    ) {
        Box(
            modifier = Modifier
                .background(budget.status.cardBrush())
                .padding(MtSpacing.xl),
        ) {
            Icon(
                imageVector = if (budget.scope == BudgetScopeUi.Total) Icons.Rounded.Wallet else Icons.Rounded.LocalOffer,
                contentDescription = null,
                tint = MtColors.TextPrimary.copy(alpha = 0.08f),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(136.dp),
            )
            Column(verticalArrangement = Arrangement.spacedBy(MtSpacing.lg)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(MtSpacing.sm),
                    ) {
                        Text(
                            text = budget.name,
                            style = MtTypography.heading2,
                            color = MtColors.TextPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(MtSpacing.xs),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            SmallPill(text = if (budget.scope == BudgetScopeUi.Total) {
                                stringResource(id = R.string.budget_detail_scope_total)
                            } else {
                                budget.categoryName?.uppercase() ?: stringResource(id = R.string.budget_detail_scope_category)
                            })
                            Text(
                                text = budget.periodLabel,
                                style = MtTypography.smallCaption,
                                color = MtColors.TextSecondary,
                            )
                        }
                    }
                    StatusBadge(status = budget.status)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(MtSpacing.xs),
                    ) {
                        Text(
                            text = if (budget.status == BudgetStatusUi.OverBudget) {
                                stringResource(id = R.string.budget_detail_exceeded_by)
                            } else {
                                stringResource(id = R.string.budget_detail_remaining_amount)
                            },
                            style = MtTypography.caption,
                            color = MtColors.TextSecondary,
                        )
                        Text(
                            text = budget.amountText,
                            style = MtTypography.displayMedium,
                            color = MtColors.TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = stringResource(id = R.string.budget_of_total, budget.budgetAmountValueText),
                            style = MtTypography.caption,
                            color = MtColors.TextSecondary,
                        )
                    }
                    ProgressRing(
                        progressPercent = budget.progressPercent,
                        progressText = budget.progressPercentText,
                        color = accent,
                    )
                }
            }
        }
    }
}

@Composable
internal fun BudgetStatsCards(
    budget: BudgetDetailUiModel,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm),
    ) {
        StatCard(
            label = stringResource(id = R.string.budget_detail_budget),
            value = budget.budgetAmountValueText,
            modifier = Modifier.weight(1f),
        )
        StatCard(
            label = stringResource(id = R.string.budget_spent),
            value = budget.spentAmountValueText,
            modifier = Modifier.weight(1f),
        )
        StatCard(
            label = budget.remainingOrExceededLabel,
            value = budget.remainingOrExceededValueText,
            accent = budget.status.accentColor(),
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
internal fun BudgetProgressDetailCard(
    budget: BudgetDetailUiModel,
    modifier: Modifier = Modifier,
) {
    val accent = budget.status.accentColor()
    val animatedProgress by animateFloatAsState(
        targetValue = (budget.progressPercent / 100f).coerceIn(0f, 1f),
        animationSpec = tween(700),
        label = "budgetProgressBar",
    )
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MtShapes.card,
        color = MtColors.SurfaceCard.copy(alpha = 0.68f),
    ) {
        Column(
            modifier = Modifier.padding(MtSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(MtSpacing.md),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(id = R.string.budget_detail_percent_used, budget.progressPercentText),
                    style = MtTypography.titleMedium,
                    color = MtColors.TextPrimary,
                )
                Text(
                    text = stringResource(id = R.string.budget_spent_of, budget.spentAmountValueText, budget.budgetAmountValueText),
                    style = MtTypography.caption,
                    color = MtColors.TextSecondary,
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(MtShapes.pill)
                    .background(MtColors.Muted.copy(alpha = 0.86f)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress)
                        .height(8.dp)
                        .clip(MtShapes.pill)
                        .background(accent),
                )
            }
            Surface(
                shape = MtShapes.large,
                color = accent.copy(alpha = 0.12f),
            ) {
                Text(
                    text = budget.progressMessage,
                    style = MtTypography.caption.copy(fontWeight = FontWeight.Medium),
                    color = accent,
                    modifier = Modifier.padding(horizontal = MtSpacing.md, vertical = MtSpacing.sm),
                )
            }
        }
    }
}

@Composable
internal fun BudgetAiInsightCard(
    insightText: String,
    onAskAiClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MtShapes.card,
        color = MtColors.SurfaceCardAlt.copy(alpha = 0.72f),
        border = androidx.compose.foundation.BorderStroke(1.dp, MtColors.Warning.copy(alpha = 0.28f)),
    ) {
        Column(
            modifier = Modifier.padding(MtSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(MtSpacing.md),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm),
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(MtShapes.pill)
                        .background(MtColors.Warning.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = MtColors.Warning,
                        modifier = Modifier.size(16.dp),
                    )
                }
                Text(
                    text = stringResource(id = R.string.budget_detail_ai_insight),
                    style = MtTypography.titleMedium,
                    color = MtColors.TextPrimary,
                )
            }
            Text(
                text = insightText,
                style = MtTypography.bodyMedium,
                color = MtColors.TextSecondary,
            )
            MtGhostButton(
                text = stringResource(id = R.string.budget_detail_view_suggestions),
                onClick = onAskAiClick,
            )
        }
    }
}

@Composable
internal fun BudgetScopeInfoCards(
    budget: BudgetDetailUiModel,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm),
    ) {
        InfoCard(
            title = if (budget.scope == BudgetScopeUi.Total) {
                stringResource(id = R.string.add_budget_total_budget)
            } else {
                stringResource(id = R.string.add_budget_category_budget)
            },
            subtitle = if (budget.scope == BudgetScopeUi.Total) {
                stringResource(id = R.string.budget_detail_scope_total_subtitle)
            } else {
                stringResource(id = R.string.budget_detail_scope_category_subtitle, budget.categoryName ?: stringResource(id = R.string.add_budget_select_category))
            },
            icon = Icons.Rounded.FolderOpen,
            modifier = Modifier.weight(1f),
        )
        InfoCard(
            title = stringResource(id = R.string.budget_detail_monthly_period),
            subtitle = "${budget.startDateText} - ${budget.endDateText}",
            icon = Icons.Rounded.CalendarMonth,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
internal fun BudgetAutoCreateRow(
    value: Boolean?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MtShapes.card,
        color = MtColors.SurfaceCardAlt.copy(alpha = 0.66f),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = MtSpacing.lg, vertical = MtSpacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MtSpacing.md),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(id = R.string.budget_detail_auto_create),
                    style = MtTypography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MtColors.TextPrimary,
                )
                Text(
                    text = if (value == null) {
                        stringResource(id = R.string.budget_detail_auto_create_unavailable)
                    } else {
                        stringResource(id = R.string.budget_detail_auto_create_edit_hint)
                    },
                    style = MtTypography.smallCaption,
                    color = MtColors.TextSecondary,
                )
            }
            Switch(
                checked = value == true,
                onCheckedChange = { onClick() },
                enabled = value != null,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = MtColors.TextPrimary,
                    checkedTrackColor = MtColors.Primary,
                    uncheckedThumbColor = MtColors.TextMuted,
                    uncheckedTrackColor = MtColors.Muted,
                    disabledUncheckedTrackColor = MtColors.Muted.copy(alpha = 0.4f),
                ),
            )
        }
    }
}

@Composable
internal fun BudgetDailySpendingChartCard(
    budget: BudgetDetailUiModel,
    isLoading: Boolean,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MtShapes.card,
        color = MtColors.SurfaceCard.copy(alpha = 0.72f),
    ) {
        Column(
            modifier = Modifier.padding(MtSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(MtSpacing.md),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(id = R.string.budget_detail_daily_spending),
                    style = MtTypography.titleMedium,
                    color = MtColors.TextPrimary,
                )
                Text(
                    text = stringResource(id = R.string.budget_detail_this_period),
                    style = MtTypography.smallCaption,
                    color = MtColors.TextMuted,
                )
            }

            when {
                isLoading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(MtShapes.large)
                            .background(MtColors.SurfaceCardAlt.copy(alpha = 0.42f)),
                    )
                }
                budget.trendPoints.isEmpty() -> {
                    EmptySectionText(
                        title = stringResource(id = R.string.budget_detail_no_trend_title),
                        message = stringResource(id = R.string.budget_detail_no_trend_message),
                    )
                }
                else -> {
                    val maxAmount = budget.trendPoints.maxOfOrNull { it.amount }?.coerceAtLeast(1f) ?: 1f
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 172.dp),
                        horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        budget.trendPoints.forEach { point ->
                            val barHeight by animateFloatAsState(
                                targetValue = (point.amount / maxAmount).coerceIn(0f, 1f),
                                animationSpec = tween(650),
                                label = "trendBarHeight",
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(MtSpacing.xs),
                            ) {
                                Spacer(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(110.dp * barHeight + 22.dp)
                                        .clip(MtShapes.large)
                                        .background(if (point.isHighlighted) MtColors.Warning else MtColors.Primary),
                                )
                                Text(
                                    text = point.label,
                                    style = MtTypography.smallCaption,
                                    color = MtColors.TextSecondary,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun BudgetTransactionsCard(
    budget: BudgetDetailUiModel,
    isLoading: Boolean,
    onSeeAllClick: () -> Unit,
    onAddTransactionClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MtShapes.card,
        color = MtColors.SurfaceCardAlt.copy(alpha = 0.74f),
    ) {
        Column(
            modifier = Modifier.padding(MtSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(MtSpacing.md),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(id = R.string.budget_detail_transactions).uppercase(),
                    style = MtTypography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MtColors.TextPrimary,
                )
                MtGhostButton(
                    text = stringResource(id = R.string.budget_see_all),
                    onClick = onSeeAllClick,
                )
            }

            when {
                isLoading -> {
                    repeat(2) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(68.dp)
                                .clip(MtShapes.large)
                                .background(MtColors.SurfaceCard.copy(alpha = 0.4f)),
                        )
                    }
                }
                budget.transactionsEmpty -> {
                    EmptySectionText(
                        title = stringResource(id = R.string.budget_detail_no_spending_title),
                        message = stringResource(id = R.string.budget_detail_no_spending_message),
                    )
                    MtOutlinedButton(
                        text = stringResource(id = R.string.budget_detail_add_transaction),
                        onClick = onAddTransactionClick,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                else -> {
                    budget.transactions.forEach { transaction ->
                        BudgetTransactionRow(transaction = transaction)
                    }
                }
            }
        }
    }
}

@Composable
private fun BudgetTransactionRow(transaction: BudgetTransactionUiModel) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MtShapes.large)
            .background(MtColors.SurfaceCard.copy(alpha = 0.52f))
            .padding(MtSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MtSpacing.md),
    ) {
        CategoryIconView(
            iconKey = transaction.categoryIconKey,
            size = 44.dp,
            backgroundColor = MtColors.Warning.copy(alpha = 0.14f),
            accentColor = MtColors.Warning,
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = transaction.title,
                style = MtTypography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                color = MtColors.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = transaction.subtitle,
                style = MtTypography.smallCaption,
                color = MtColors.TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(
            text = transaction.amountText,
            style = MtTypography.titleMedium,
            color = MtColors.TextPrimary,
            maxLines = 1,
        )
    }
}

@Composable
private fun ProgressRing(
    progressPercent: Float,
    progressText: String,
    color: Color,
) {
    val animatedProgress by animateFloatAsState(
        targetValue = (progressPercent / 100f).coerceIn(0f, 1f),
        animationSpec = tween(700),
        label = "budgetProgressRing",
    )
    Box(
        modifier = Modifier.size(96.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawArc(
                color = MtColors.TextPrimary.copy(alpha = 0.12f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round),
            )
            drawArc(
                color = color,
                startAngle = -90f,
                sweepAngle = 360f * animatedProgress.coerceAtMost(1f),
                useCenter = false,
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round),
            )
        }
        Text(
            text = progressText,
            style = MtTypography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MtColors.TextPrimary,
        )
    }
}

@Composable
private fun StatusBadge(status: BudgetStatusUi) {
    val accent = status.accentColor()
    Surface(
        shape = MtShapes.pill,
        color = accent.copy(alpha = 0.12f),
        border = androidx.compose.foundation.BorderStroke(1.dp, accent.copy(alpha = 0.42f)),
    ) {
        Text(
            text = when (status) {
                BudgetStatusUi.OnTrack -> stringResource(id = R.string.budget_status_on_track)
                BudgetStatusUi.NearLimit -> stringResource(id = R.string.budget_status_near_limit)
                BudgetStatusUi.OverBudget -> stringResource(id = R.string.budget_status_over_budget)
            },
            style = MtTypography.smallCaption.copy(fontWeight = FontWeight.SemiBold),
            color = accent,
            modifier = Modifier.padding(horizontal = MtSpacing.sm, vertical = MtSpacing.xs),
        )
    }
}

@Composable
private fun StatCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    accent: Color = MtColors.TextPrimary,
) {
    Surface(
        modifier = modifier.heightIn(min = 92.dp),
        shape = MtShapes.large,
        color = MtColors.SurfaceCard.copy(alpha = 0.72f),
    ) {
        Column(
            modifier = Modifier.padding(MtSpacing.md),
            verticalArrangement = Arrangement.spacedBy(MtSpacing.xs),
        ) {
            Text(
                text = label.uppercase(),
                style = MtTypography.smallCaption,
                color = MtColors.TextMuted,
            )
            Text(
                text = value,
                style = MtTypography.titleMedium,
                color = accent,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun InfoCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.heightIn(min = 124.dp),
        shape = MtShapes.large,
        color = MtColors.SurfaceCard.copy(alpha = 0.66f),
    ) {
        Column(
            modifier = Modifier.padding(MtSpacing.md),
            verticalArrangement = Arrangement.spacedBy(MtSpacing.sm),
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(MtShapes.pill)
                    .background(MtColors.Primary.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MtColors.Primary,
                    modifier = Modifier.size(18.dp),
                )
            }
            Text(
                text = title,
                style = MtTypography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MtColors.TextPrimary,
            )
            Text(
                text = subtitle,
                style = MtTypography.smallCaption,
                color = MtColors.TextSecondary,
            )
        }
    }
}

@Composable
private fun SmallPill(text: String) {
    Surface(
        shape = MtShapes.pill,
        color = MtColors.TextPrimary.copy(alpha = 0.08f),
    ) {
        Text(
            text = text,
            style = MtTypography.smallCaption,
            color = MtColors.TextPrimary,
            modifier = Modifier.padding(horizontal = MtSpacing.sm, vertical = 6.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun EmptySectionText(
    title: String,
    message: String,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(MtSpacing.xs),
    ) {
        Text(
            text = title,
            style = MtTypography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
            color = MtColors.TextPrimary,
            textAlign = TextAlign.Center,
        )
        Text(
            text = message,
            style = MtTypography.bodyMedium,
            color = MtColors.TextSecondary,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
internal fun BudgetDetailLoadingState(modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(MtSpacing.lg),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            start = MtSpacing.lg,
            end = MtSpacing.lg,
            top = MtSpacing.md,
            bottom = MtSpacing.xxl,
        ),
    ) {
        items(5) { index ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (index == 0) 240.dp else 110.dp)
                    .clip(if (index == 0) RoundedCornerShape(28.dp) else MtShapes.large)
                    .background(MtColors.SurfaceCard.copy(alpha = 0.36f)),
            )
        }
    }
}

@Composable
internal fun BudgetDetailErrorState(
    error: AppError?,
    onRetryClick: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isNotFound = error is AppError.NotFound
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(MtSpacing.lg),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Surface(
            shape = MtShapes.card,
            color = MtColors.SurfaceCardAlt.copy(alpha = 0.86f),
            border = androidx.compose.foundation.BorderStroke(
                1.dp,
                if (isNotFound) MtColors.Stroke.copy(alpha = 0.42f) else MtColors.Danger.copy(alpha = 0.36f),
            ),
        ) {
            Column(
                modifier = Modifier.padding(MtSpacing.xl),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(MtSpacing.md),
            ) {
                Text(
                    text = if (isNotFound) {
                        stringResource(id = R.string.budget_detail_not_found)
                    } else {
                        stringResource(id = R.string.budget_detail_load_error_title)
                    },
                    style = MtTypography.titleLarge,
                    color = MtColors.TextPrimary,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = if (isNotFound) {
                        stringResource(id = R.string.budget_detail_not_found_message)
                    } else {
                        error?.localizedMessage() ?: stringResource(id = R.string.budget_detail_load_error_message)
                    },
                    style = MtTypography.bodyMedium,
                    color = MtColors.TextSecondary,
                    textAlign = TextAlign.Center,
                )
                if (!isNotFound) {
                    MtPrimaryButton(
                        text = stringResource(id = R.string.common_try_again),
                        onClick = onRetryClick,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                MtOutlinedButton(
                    text = stringResource(id = R.string.common_back),
                    onClick = onBackClick,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
internal fun DeleteBudgetDialog(
    visible: Boolean,
    isDeleting: Boolean,
    onDismissRequest: () -> Unit,
    onConfirmClick: () -> Unit,
) {
    if (!visible) return

    AlertDialog(
        onDismissRequest = onDismissRequest,
        containerColor = MtColors.SurfaceCardAlt,
        title = {
            Text(
                text = stringResource(id = R.string.budget_detail_delete_title),
                style = MtTypography.titleLarge,
                color = MtColors.TextPrimary,
            )
        },
        text = {
            Text(
                text = stringResource(id = R.string.budget_detail_delete_message),
                style = MtTypography.bodyMedium,
                color = MtColors.TextSecondary,
            )
        },
        dismissButton = {
            MtOutlinedButton(
                text = stringResource(id = R.string.common_cancel),
                onClick = onDismissRequest,
                enabled = !isDeleting,
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirmClick,
                enabled = !isDeleting,
                shape = MtShapes.pill,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MtColors.Danger,
                    contentColor = MtColors.TextPrimary,
                    disabledContainerColor = MtColors.Muted,
                    disabledContentColor = MtColors.TextMuted,
                ),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(MtSpacing.xs),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Delete,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = stringResource(id = R.string.budget_detail_delete_confirm),
                        style = MtTypography.button,
                    )
                }
            }
        },
    )
}
