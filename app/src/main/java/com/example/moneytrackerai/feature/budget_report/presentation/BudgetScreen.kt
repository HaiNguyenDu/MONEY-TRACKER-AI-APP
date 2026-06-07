package com.example.moneytrackerai.feature.budget_report.presentation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtSpacing
import com.example.moneytrackerai.feature.budget_report.presentation.component.BudgetAlertCard
import com.example.moneytrackerai.feature.budget_report.presentation.component.BudgetEmptyState
import com.example.moneytrackerai.feature.budget_report.presentation.component.BudgetErrorState
import com.example.moneytrackerai.feature.budget_report.presentation.component.BudgetHeader
import com.example.moneytrackerai.feature.budget_report.presentation.component.BudgetLoadingState
import com.example.moneytrackerai.feature.budget_report.presentation.component.BudgetPeriodSelector
import com.example.moneytrackerai.feature.budget_report.presentation.component.BudgetStatsRow
import com.example.moneytrackerai.feature.budget_report.presentation.component.BudgetSummaryCard
import com.example.moneytrackerai.feature.budget_report.presentation.component.CategoryBudgetCard
import com.example.moneytrackerai.feature.budget_report.presentation.component.CategoryBudgetSectionHeader
import com.example.moneytrackerai.feature.budget_report.presentation.component.CreateBudgetCard
import com.example.moneytrackerai.shared.component.CoinyBottomNavContentPadding

@Composable
fun BudgetScreen(
    uiState: BudgetUiState,
    onEvent: (BudgetUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MtColors.Primary.copy(alpha = 0.46f),
                        MtColors.SurfaceCard.copy(alpha = 0.62f),
                        MtColors.Background,
                        MtColors.SurfaceCardAlt,
                    ),
                ),
            ),
    ) {
        AnimatedContent(
            targetState = when {
                uiState.isLoading -> "loading"
                uiState.error != null -> "error"
                uiState.isEmpty -> "empty"
                else -> "content"
            },
            transitionSpec = {
                fadeIn(animationSpec = tween(240)) + slideInVertically(tween(260)) { it / 16 } togetherWith
                    fadeOut(animationSpec = tween(140)) + slideOutVertically(tween(160)) { -it / 24 }
            },
            label = "budgetScreenState",
        ) { state ->
            when (state) {
                "loading" -> BudgetLoadingState(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .padding(horizontal = MtSpacing.xl),
                )

                "error" -> BudgetErrorState(
                    error = uiState.error,
                    onRetryClick = { onEvent(BudgetUiEvent.OnRetryClick) },
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .padding(horizontal = MtSpacing.xl),
                )

                "empty" -> BudgetEmptyState(
                    periodLabel = uiState.selectedPeriod.displayLabel(),
                    onPreviousMonthClick = { onEvent(BudgetUiEvent.OnPreviousMonthClick) },
                    onNextMonthClick = { onEvent(BudgetUiEvent.OnNextMonthClick) },
                    onCreateBudgetClick = { onEvent(BudgetUiEvent.OnCreateBudgetClick) },
                    onAddBudgetClick = { onEvent(BudgetUiEvent.OnAddBudgetClick) },
                    modifier = Modifier.fillMaxSize(),
                )

                else -> LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding(),
                    verticalArrangement = Arrangement.spacedBy(MtSpacing.lg),
                    contentPadding = PaddingValues(
                        start = MtSpacing.xl,
                        top = MtSpacing.xl,
                        end = MtSpacing.xl,
                        bottom = CoinyBottomNavContentPadding,
                    ),
                ) {
                    item {
                        BudgetHeader(
                            onAddBudgetClick = { onEvent(BudgetUiEvent.OnAddBudgetClick) },
                        )
                    }
                    item {
                        BudgetPeriodSelector(
                            periodLabel = uiState.selectedPeriod.displayLabel(),
                            onPreviousMonthClick = { onEvent(BudgetUiEvent.OnPreviousMonthClick) },
                            onNextMonthClick = { onEvent(BudgetUiEvent.OnNextMonthClick) },
                            onPeriodClick = { onEvent(BudgetUiEvent.OnPeriodClick) },
                            modifier = Modifier.padding(top = MtSpacing.xs),
                        )
                    }
                    uiState.totalBudget?.let { totalBudget ->
                        item {
                            BudgetSummaryCard(
                                totalBudget = totalBudget,
                                warningCount = uiState.warningCount,
                            )
                        }
                        item {
                            BudgetStatsRow(
                                spentAmount = totalBudget.spentAmount,
                                warningCount = uiState.warningCount,
                            )
                        }
                    }
                    item {
                        AnimatedVisibility(
                            visible = uiState.exceededBudgets.isNotEmpty(),
                            enter = fadeIn(tween(220)) + slideInVertically(tween(260)) { it / 8 },
                            exit = fadeOut(tween(160)),
                        ) {
                            val alertBudget = uiState.exceededBudgets.first()
                            BudgetAlertCard(
                                budget = alertBudget,
                                onReviewSpendingClick = {
                                    onEvent(BudgetUiEvent.OnReviewSpendingClick(alertBudget.id))
                                },
                            )
                        }
                    }
                    item {
                        CategoryBudgetSectionHeader(
                            onSeeAllClick = { onEvent(BudgetUiEvent.OnSeeAllCategoryBudgetsClick) },
                        )
                    }
                    itemsIndexed(
                        items = uiState.categoryBudgets,
                        key = { _, item -> item.id },
                    ) { index, budget ->
                        CategoryBudgetCard(
                            budget = budget,
                            animationDelayMillis = (index * 45).coerceAtMost(180),
                            onClick = { onEvent(BudgetUiEvent.OnBudgetClick(budget.id)) },
                        )
                    }
                    item {
                        CreateBudgetCard(
                            onClick = { onEvent(BudgetUiEvent.OnCreateBudgetClick) },
                            modifier = Modifier.padding(top = MtSpacing.sm),
                        )
                    }
                }
            }
        }
    }
}
