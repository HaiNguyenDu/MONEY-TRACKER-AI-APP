package com.example.moneytrackerai.feature.budget_report.presentation.add

sealed interface BudgetFormMode {
    data object Create : BudgetFormMode
    data class Edit(val budgetId: String) : BudgetFormMode
    data class DraftEdit(val draftId: String) : BudgetFormMode
}

fun BudgetFormMode.isEditLike(): Boolean {
    return this is BudgetFormMode.Edit || this is BudgetFormMode.DraftEdit
}
