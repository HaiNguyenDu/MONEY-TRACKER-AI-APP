package com.example.moneytrackerai.feature.budget_report.domain.model

import java.math.BigDecimal

data class BudgetSummary(
    val totalBudget: TotalBudgetSummary?,
    val categoryBudgets: List<CategoryBudget>,
    val exceededBudgets: List<CategoryBudget>,
    val warningCount: Int,
)

data class TotalBudgetSummary(
    val budgetAmount: BigDecimal,
    val spentAmount: BigDecimal,
    val remainingAmount: BigDecimal,
    val exceededAmount: BigDecimal,
    val progressPercent: Double,
    val isExceeded: Boolean,
    val currencyCode: String,
)

data class CategoryBudget(
    val id: String,
    val name: String,
    val displayName: String,
    val category: BudgetCategory?,
    val budgetAmount: BigDecimal,
    val spentAmount: BigDecimal,
    val remainingAmount: BigDecimal,
    val exceededAmount: BigDecimal,
    val progressPercent: Double,
    val isExceeded: Boolean,
    val currencyCode: String,
) {
    val status: BudgetStatus = budgetStatus(progressPercent, isExceeded)
}
