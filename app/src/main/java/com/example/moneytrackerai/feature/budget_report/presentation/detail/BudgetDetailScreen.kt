package com.example.moneytrackerai.feature.budget_report.presentation.detail

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.Composable
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtSpacing
import com.example.moneytrackerai.feature.budget_report.presentation.detail.component.BudgetAiInsightCard
import com.example.moneytrackerai.feature.budget_report.presentation.detail.component.BudgetAutoCreateRow
import com.example.moneytrackerai.feature.budget_report.presentation.detail.component.BudgetDailySpendingChartCard
import com.example.moneytrackerai.feature.budget_report.presentation.detail.component.BudgetDetailErrorState
import com.example.moneytrackerai.feature.budget_report.presentation.detail.component.BudgetDetailHeader
import com.example.moneytrackerai.feature.budget_report.presentation.detail.component.BudgetDetailLoadingState
import com.example.moneytrackerai.feature.budget_report.presentation.detail.component.BudgetHeroCard
import com.example.moneytrackerai.feature.budget_report.presentation.detail.component.BudgetProgressDetailCard
import com.example.moneytrackerai.feature.budget_report.presentation.detail.component.BudgetScopeInfoCards
import com.example.moneytrackerai.feature.budget_report.presentation.detail.component.BudgetStatsCards
import com.example.moneytrackerai.feature.budget_report.presentation.detail.component.BudgetTransactionsCard
import com.example.moneytrackerai.feature.budget_report.presentation.detail.component.DeleteBudgetDialog
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.stringResource
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.designsystem.MtShapes
import com.example.moneytrackerai.core.designsystem.MtTypography
import com.example.moneytrackerai.core.designsystem.component.MtPrimaryButton
import androidx.compose.ui.graphics.Color

@Composable
fun BudgetDetailScreen(
    uiState: BudgetDetailUiState,
    onEvent: (BudgetDetailUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BudgetDetailBackground),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = MtColors.TextPrimary.copy(alpha = 0.12f),
                radius = size.minDimension * 0.42f,
                center = Offset(size.width * 0.92f, size.height * 0.06f),
            )
            drawCircle(
                color = MtColors.Primary.copy(alpha = 0.18f),
                radius = size.minDimension * 0.68f,
                center = Offset(size.width * 0.08f, size.height * 0.85f),
            )
        }

        Column(modifier = Modifier.fillMaxSize()) {
            BudgetDetailHeader(
                onBackClick = { onEvent(BudgetDetailUiEvent.OnBackClick) },
                onEditClick = { onEvent(BudgetDetailUiEvent.OnEditClick) },
            )

            AnimatedContent(
                targetState = when {
                    uiState.isLoading -> "loading"
                    uiState.error != null || uiState.budget == null -> "error"
                    else -> "content"
                },
                transitionSpec = {
                    fadeIn(tween(220)) + slideInVertically(tween(260)) { it / 14 } togetherWith
                        fadeOut(tween(160)) + slideOutVertically(tween(180)) { -it / 18 }
                },
                label = "budgetDetailState",
            ) { state ->
                when (state) {
                    "loading" -> BudgetDetailLoadingState()
                    "error" -> BudgetDetailErrorState(
                        error = uiState.error,
                        onRetryClick = { onEvent(BudgetDetailUiEvent.OnRetryClick) },
                        onBackClick = { onEvent(BudgetDetailUiEvent.OnBackClick) },
                    )
                    else -> {
                        val budget = uiState.budget ?: return@AnimatedContent
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .navigationBarsPadding(),
                            verticalArrangement = Arrangement.spacedBy(MtSpacing.lg),
                            contentPadding = PaddingValues(
                                start = MtSpacing.lg,
                                end = MtSpacing.lg,
                                top = MtSpacing.md,
                                bottom = 32.dp,
                            ),
                        ) {
                            item { BudgetHeroCard(budget = budget) }
                            item { BudgetStatsCards(budget = budget) }
                            item { BudgetProgressDetailCard(budget = budget) }
                            item {
                                BudgetAiInsightCard(
                                    insightText = budget.aiInsightText,
                                    onAskAiClick = { onEvent(BudgetDetailUiEvent.OnAskAiClick) },
                                )
                            }
                            item { BudgetScopeInfoCards(budget = budget) }
                            item {
                                BudgetAutoCreateRow(
                                    value = budget.autoCreateNextPeriod,
                                    onClick = { onEvent(BudgetDetailUiEvent.OnAutoCreateToggleClick) },
                                )
                            }
                            item {
                                BudgetDailySpendingChartCard(
                                    budget = budget,
                                    isLoading = uiState.trendLoading,
                                )
                            }
                            item {
                                BudgetTransactionsCard(
                                    budget = budget,
                                    isLoading = uiState.relatedTransactionsLoading,
                                    onSeeAllClick = { onEvent(BudgetDetailUiEvent.OnSeeAllTransactionsClick) },
                                    onAddTransactionClick = { onEvent(BudgetDetailUiEvent.OnAddTransactionClick) },
                                )
                            }
                            item {
                                Surface(
                                    shape = MtShapes.card,
                                    color = MtColors.SurfaceCard.copy(alpha = 0.28f),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(MtSpacing.lg),
                                        verticalArrangement = Arrangement.spacedBy(MtSpacing.lg),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                    ) {
                                        MtPrimaryButton(
                                            text = stringResource(id = R.string.budget_detail_edit_budget),
                                            onClick = { onEvent(BudgetDetailUiEvent.OnEditClick) },
                                            modifier = Modifier.fillMaxWidth(),
                                        )
                                        Text(
                                            text = stringResource(id = R.string.budget_detail_delete_budget),
                                            style = MtTypography.button,
                                            color = MtColors.Danger,
                                            modifier = Modifier
                                                .clickable { onEvent(BudgetDetailUiEvent.OnDeleteClick) }
                                                .padding(vertical = MtSpacing.xs)
                                                .background(MtColors.Transparent),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        DeleteBudgetDialog(
            visible = uiState.showDeleteConfirmDialog,
            isDeleting = uiState.isDeleting,
            onDismissRequest = { onEvent(BudgetDetailUiEvent.OnDismissDeleteDialog) },
            onConfirmClick = { onEvent(BudgetDetailUiEvent.OnConfirmDeleteClick) },
        )
    }
}

private val BudgetDetailBackground = Brush.verticalGradient(
    colors = listOf(
        Color(0xFFB9A7D8),
        MtColors.SurfaceCard.copy(alpha = 0.92f),
        MtColors.Background,
    ),
)
