package com.example.moneytrackerai.feature.budget_report.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun BudgetRoute(
    onNavigateToAddBudget: () -> Unit,
    onNavigateToBudgetDetail: (String) -> Unit,
    onNavigateToNotifications: () -> Unit,
    onOpenPeriodPicker: () -> Unit,
    onShowError: (com.example.moneytrackerai.core.common.result.AppError) -> Unit = {},
    viewModel: BudgetViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                BudgetUiEffect.NavigateToAddBudget -> onNavigateToAddBudget()
                is BudgetUiEffect.NavigateToBudgetDetail -> onNavigateToBudgetDetail(effect.budgetId)
                BudgetUiEffect.NavigateToNotifications -> onNavigateToNotifications()
                BudgetUiEffect.NavigateToPeriodPicker -> onOpenPeriodPicker()
                is BudgetUiEffect.ShowError -> onShowError(effect.error)
            }
        }
    }

    BudgetScreen(
        uiState = uiState,
        onEvent = viewModel::onEvent,
    )
}
