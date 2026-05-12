package com.example.moneytrackerai.feature.budget_report.presentation.detail

sealed interface BudgetDetailUiEvent {
    data object OnBackClick : BudgetDetailUiEvent
    data object OnEditClick : BudgetDetailUiEvent
    data object OnRetryClick : BudgetDetailUiEvent
    data object OnDeleteClick : BudgetDetailUiEvent
    data object OnConfirmDeleteClick : BudgetDetailUiEvent
    data object OnDismissDeleteDialog : BudgetDetailUiEvent
    data object OnAddTransactionClick : BudgetDetailUiEvent
    data object OnSeeAllTransactionsClick : BudgetDetailUiEvent
    data object OnAskAiClick : BudgetDetailUiEvent
    data object OnAutoCreateToggleClick : BudgetDetailUiEvent
}
