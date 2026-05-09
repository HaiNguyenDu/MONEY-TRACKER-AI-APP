package com.example.moneytrackerai.feature.budget_report.presentation

import com.example.moneytrackerai.core.common.result.AppError
import com.example.moneytrackerai.feature.budget_report.domain.model.BudgetPeriod
import com.example.moneytrackerai.feature.budget_report.domain.model.BudgetStatus

data class BudgetUiState(
    val isLoading: Boolean = true,
    val selectedPeriod: BudgetPeriod = BudgetPeriod.current(),
    val totalBudget: TotalBudgetUiModel? = null,
    val categoryBudgets: List<CategoryBudgetUiModel> = emptyList(),
    val exceededBudgets: List<CategoryBudgetUiModel> = emptyList(),
    val warningCount: Int = 0,
    val error: AppError? = null,
) {
    val isEmpty: Boolean
        get() = !isLoading && error == null && totalBudget == null && categoryBudgets.isEmpty()
}

data class TotalBudgetUiModel(
    val budgetAmount: String,
    val spentAmount: String,
    val remainingAmount: String,
    val progressPercent: Int,
    val progress: Float,
    val isExceeded: Boolean,
)

data class CategoryBudgetUiModel(
    val id: String,
    val name: String,
    val iconKey: String?,
    val spentAmount: String,
    val budgetAmount: String,
    val remainingAmount: String,
    val exceededAmount: String,
    val progressPercent: Int,
    val progress: Float,
    val isExceeded: Boolean,
    val status: BudgetStatus,
)
