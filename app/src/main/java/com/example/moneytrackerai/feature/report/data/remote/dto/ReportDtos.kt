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
    val name: String?,
    val icon: String?,
    val amount: String?,
    val currencyCode: String?,
)

data class ReportBudgetProgressResponseDto(
    val spentAmount: String?,
    val budgetAmount: String?,
    val remainingAmount: String?,
    val progressPercent: Double?,
    val warningCount: Int?,
    val currencyCode: String?,
)
