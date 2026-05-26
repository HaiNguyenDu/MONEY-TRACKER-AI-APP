package com.example.moneytrackerai.feature.report.data.remote.dto

data class ReportOverviewResponseDto(
    val startDate: String?,
    val endDate: String?,
    val currencyCode: String?,
    val totalIncome: String?,
    val totalExpense: String?,
    val netBalance: String?,
    val transactionCount: Int?,
    val incomeTransactionCount: Int?,
    val expenseTransactionCount: Int?,
    val averageDailyExpense: String?,
    val topExpenseCategory: ReportCategorySummaryDto?,
)

data class ReportCategorySummaryDto(
    val id: String?,
    val categoryId: String? = null,
    val name: String?,
    val displayName: String? = null,
    val icon: String?,
    val color: String? = null,
    val type: String? = null,
    val amount: String?,
    val currencyCode: String?,
    val transactionCount: Int? = null,
    val percent: Double? = null,
)

data class ReportBudgetProgressResponseDto(
    val budgetId: String? = null,
    val name: String? = null,
    val spentAmount: String?,
    val budgetAmount: String?,
    val remainingAmount: String?,
    val exceededAmount: String? = null,
    val progressPercent: Double?,
    val isExceeded: Boolean? = null,
    val warningCount: Int?,
    val currencyCode: String?,
    val categoryBudgets: List<ReportCategoryBudgetDto> = emptyList(),
)

data class ReportCategoryBudgetDto(
    val budgetId: String?,
    val categoryId: String?,
    val categoryName: String?,
    val categoryDisplayName: String? = null,
    val categoryIcon: String?,
    val budgetAmount: String?,
    val spentAmount: String?,
    val remainingAmount: String?,
    val exceededAmount: String?,
    val progressPercent: Double?,
    val isExceeded: Boolean?,
    val currencyCode: String?,
)

data class ReportWalletSummaryDto(
    val walletId: String?,
    val walletName: String?,
    val walletType: String?,
    val walletIcon: String?,
    val walletColor: String?,
    val currencyCode: String?,
    val totalIncome: String?,
    val totalExpense: String?,
    val netBalance: String?,
    val transactionCount: Int?,
    val percentOfExpense: Double?,
)

data class ReportDatePointDto(
    val label: String?,
    val startDate: String?,
    val endDate: String?,
    val totalIncome: String?,
    val totalExpense: String?,
    val netBalance: String?,
    val transactionCount: Int?,
)
