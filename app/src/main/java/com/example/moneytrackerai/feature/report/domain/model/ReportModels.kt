package com.example.moneytrackerai.feature.report.domain.model

import java.math.BigDecimal

data class ReportOverview(
    val startDate: String?,
    val endDate: String?,
    val currencyCode: String,
    val totalIncome: BigDecimal,
    val totalExpense: BigDecimal,
    val netBalance: BigDecimal,
    val transactionCount: Int,
    val incomeTransactionCount: Int,
    val expenseTransactionCount: Int,
    val averageDailyExpense: BigDecimal,
    val topExpenseCategory: ReportCategorySummary?,
)

data class ReportCategorySummary(
    val id: String?,
    val name: String,
    val iconKey: String?,
    val amount: BigDecimal,
    val currencyCode: String,
)

data class ReportBudgetProgress(
    val spentAmount: BigDecimal,
    val budgetAmount: BigDecimal,
    val remainingAmount: BigDecimal,
    val progressPercent: Double,
    val warningCount: Int,
    val currencyCode: String,
) {
    val hasBudget: Boolean
        get() = budgetAmount > BigDecimal.ZERO
}
