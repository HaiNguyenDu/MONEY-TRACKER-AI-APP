package com.example.moneytrackerai.feature.budget_report.presentation

import com.example.moneytrackerai.core.common.result.AppError

sealed interface BudgetUiEffect {
    data object NavigateToAddBudget : BudgetUiEffect
    data class NavigateToBudgetDetail(val budgetId: String) : BudgetUiEffect
    data object NavigateToNotifications : BudgetUiEffect
    data object NavigateToPeriodPicker : BudgetUiEffect
    data class ShowError(val error: AppError) : BudgetUiEffect
}
