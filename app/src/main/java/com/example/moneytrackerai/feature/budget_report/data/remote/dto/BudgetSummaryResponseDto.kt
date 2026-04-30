package com.example.moneytrackerai.feature.budget_report.data.remote.dto

data class BudgetSummaryResponseDto(
    val totalBudget: TotalBudgetSummaryDto?,
    val categoryBudgets: List<CategoryBudgetResponseDto>,
    val exceededBudgets: List<CategoryBudgetResponseDto>,
    val warningCount: Int?,
)

data class TotalBudgetSummaryDto(
    val budgetAmount: String?,
    val spentAmount: String?,
    val remainingAmount: String?,
    val exceededAmount: String?,
    val progressPercent: Double?,
    val isExceeded: Boolean?,
    val currencyCode: String?,
)
