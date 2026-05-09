package com.example.moneytrackerai.feature.budget_report.presentation

sealed interface BudgetUiEvent {
    data object OnAddBudgetClick : BudgetUiEvent
    data object OnPeriodClick : BudgetUiEvent
    data object OnPreviousMonthClick : BudgetUiEvent
    data object OnNextMonthClick : BudgetUiEvent
    data object OnRetryClick : BudgetUiEvent
    data object OnRefresh : BudgetUiEvent
    data class OnBudgetClick(val budgetId: String) : BudgetUiEvent
    data class OnReviewSpendingClick(val budgetId: String) : BudgetUiEvent
    data object OnCreateBudgetClick : BudgetUiEvent
    data object OnSeeAllCategoryBudgetsClick : BudgetUiEvent
}
