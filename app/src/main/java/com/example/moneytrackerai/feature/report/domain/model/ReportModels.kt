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
    val color: String? = null,
    val type: String? = null,
    val amount: BigDecimal,
    val currencyCode: String,
    val transactionCount: Int = 0,
    val percent: Double = 0.0,
)

data class ReportBudgetProgress(
    val budgetId: String? = null,
    val name: String? = null,
    val spentAmount: BigDecimal,
    val budgetAmount: BigDecimal,
    val remainingAmount: BigDecimal,
    val exceededAmount: BigDecimal = BigDecimal.ZERO,
    val progressPercent: Double,
    val isExceeded: Boolean = false,
    val warningCount: Int,
    val currencyCode: String,
    val categoryBudgets: List<ReportCategoryBudget> = emptyList(),
) {
    val hasBudget: Boolean
        get() = budgetAmount > BigDecimal.ZERO
}

data class ReportCategoryBudget(
    val budgetId: String?,
    val categoryId: String?,
    val categoryName: String,
    val categoryIcon: String?,
    val budgetAmount: BigDecimal,
    val spentAmount: BigDecimal,
    val remainingAmount: BigDecimal,
    val exceededAmount: BigDecimal,
    val progressPercent: Double,
    val isExceeded: Boolean,
    val currencyCode: String,
)

data class ReportWalletSummary(
    val walletId: String?,
    val walletName: String,
    val walletType: String?,
    val walletIcon: String?,
    val walletColor: String?,
    val currencyCode: String,
    val totalIncome: BigDecimal,
    val totalExpense: BigDecimal,
    val netBalance: BigDecimal,
    val transactionCount: Int,
    val percentOfExpense: Double,
)

data class ReportDatePoint(
    val label: String,
    val startDate: String?,
    val endDate: String?,
    val totalIncome: BigDecimal,
    val totalExpense: BigDecimal,
    val netBalance: BigDecimal,
    val transactionCount: Int,
)
