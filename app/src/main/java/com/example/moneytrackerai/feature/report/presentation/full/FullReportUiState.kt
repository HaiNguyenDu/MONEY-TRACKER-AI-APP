package com.example.moneytrackerai.feature.report.presentation.full

import com.example.moneytrackerai.core.common.result.AppError

data class FullReportUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val error: AppError? = null,
    val selectedYear: Int = currentReportMonth().first,
    val selectedMonth: Int = currentReportMonth().second,
    val selectedMonthLabel: String = formatReportMonth(currentReportMonth().first, currentReportMonth().second),
    val selectedStartDate: String = "",
    val selectedEndDate: String = "",
    val selectedTab: FullReportTab = FullReportTab.Overview,
    val selectedTrendGroup: ReportTrendGroup = ReportTrendGroup.Day,
    val activeCurrencyCode: String = "VND",
    val overview: ReportOverviewUiModel? = null,
    val categories: List<CategoryReportUiModel> = emptyList(),
    val wallets: List<WalletReportUiModel> = emptyList(),
    val datePoints: List<DateReportPointUiModel> = emptyList(),
    val budget: BudgetProgressUiModel? = null,
    val aiInsightText: String = "Add more transactions to unlock smarter insights.",
) {
    val isEmpty: Boolean
        get() = overview?.transactionCount == 0 &&
            categories.isEmpty() &&
            wallets.isEmpty() &&
            datePoints.none { it.hasActivity } &&
            budget?.hasBudget != true
}

enum class FullReportTab {
    Overview,
    Category,
    Wallet,
    Trend,
    Budget,
}

enum class ReportTrendGroup(val queryValue: String) {
    Day("day"),
    Week("week"),
    Month("month"),
}

data class ReportOverviewUiModel(
    val netBalance: String,
    val totalIncome: String,
    val totalExpense: String,
    val transactionCount: Int,
    val averageDailyExpense: String,
    val topExpenseCategory: String?,
)

data class CategoryReportUiModel(
    val id: String?,
    val name: String,
    val iconKey: String?,
    val amount: String,
    val rawAmount: Float,
    val percent: Float,
    val transactionCount: Int,
)

data class WalletReportUiModel(
    val id: String?,
    val name: String,
    val typeLabel: String,
    val iconRes: Int,
    val income: String,
    val expense: String,
    val net: String,
    val transactionCount: Int,
    val percentOfExpense: Float,
)

data class DateReportPointUiModel(
    val label: String,
    val income: String,
    val expense: String,
    val net: String,
    val rawIncome: Float,
    val rawExpense: Float,
    val rawNet: Float,
    val transactionCount: Int,
) {
    val hasActivity: Boolean
        get() = rawIncome > 0f || rawExpense > 0f || transactionCount > 0
}

data class BudgetProgressUiModel(
    val name: String,
    val budgetAmount: String,
    val spentAmount: String,
    val remainingAmount: String,
    val exceededAmount: String,
    val progressPercent: Float,
    val progressLabel: String,
    val warningCount: Int,
    val isExceeded: Boolean,
    val hasBudget: Boolean,
    val categoryBudgets: List<CategoryBudgetUiModel>,
)

data class CategoryBudgetUiModel(
    val categoryId: String?,
    val name: String,
    val iconKey: String?,
    val spentAmount: String,
    val budgetAmount: String,
    val remainingAmount: String,
    val progressPercent: Float,
    val isExceeded: Boolean,
    val statusLabel: String,
)

private fun currentReportMonth(): Pair<Int, Int> {
    val calendar = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"), java.util.Locale.US)
    return calendar.get(java.util.Calendar.YEAR) to calendar.get(java.util.Calendar.MONTH) + 1
}

fun formatReportMonth(year: Int, month: Int): String {
    val monthName = java.text.DateFormatSymbols
        .getInstance(java.util.Locale.ENGLISH)
        .months
        .getOrNull(month - 1)
        .orEmpty()
    return "$monthName $year"
}
