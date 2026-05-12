package com.example.moneytrackerai.feature.budget_report.presentation.add

import com.example.moneytrackerai.shared.component.UiMessage

sealed interface AddBudgetUiEffect {
    data object NavigateBack : AddBudgetUiEffect
    data class BudgetSaved(val budgetId: String) : AddBudgetUiEffect
    data class ShowMessage(val message: UiMessage) : AddBudgetUiEffect
}
