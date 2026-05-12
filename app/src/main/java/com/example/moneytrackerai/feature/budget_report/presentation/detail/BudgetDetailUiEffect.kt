package com.example.moneytrackerai.feature.budget_report.presentation.detail

import com.example.moneytrackerai.shared.component.UiMessage

sealed interface BudgetDetailUiEffect {
    data object NavigateBack : BudgetDetailUiEffect
    data class NavigateToEditBudget(val budgetId: String) : BudgetDetailUiEffect
    data object NavigateToAddTransaction : BudgetDetailUiEffect
    data object NavigateToBudgetTransactions : BudgetDetailUiEffect
    data object NavigateToAiChat : BudgetDetailUiEffect
    data class ShowMessage(val message: UiMessage) : BudgetDetailUiEffect
}
