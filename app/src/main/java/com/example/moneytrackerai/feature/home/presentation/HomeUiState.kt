package com.example.moneytrackerai.feature.home.presentation

import androidx.annotation.DrawableRes
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.common.result.AppError
import com.example.moneytrackerai.shared.component.timeperiod.TimePeriodDate
import java.text.DateFormatSymbols
import java.util.Locale

data class HomeUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val error: AppError? = null,
    val userName: String = "Coiny user",
    val totalBalance: String = "0 VND",
    val income: String = "0 VND",
    val expense: String = "0 VND",
    val netBalance: String = "0 VND",
    val transactionCount: Int = 0,
    val topExpenseCategory: String? = null,
    val aiInsightText: String = "Your monthly report is loading.",
    val selectedTimeframe: HomeTimeframe = HomeTimeframe.Month,
    val selectedMonthYear: Int = currentHomeMonth().year,
    val selectedMonth: Int = currentHomeMonth().month,
    val monthLabel: String = formatHomeMonthLabel(selectedMonthYear, selectedMonth),
    val isTimePeriodPickerVisible: Boolean = false,
    val selectedStartDate: String = "",
    val selectedEndDate: String = "",
    val wallets: List<HomeWalletUiModel> = emptyList(),
    val quickActions: List<HomeQuickActionUiModel> = defaultQuickActions,
    val transactions: List<HomeTransactionUiModel> = emptyList(),
    val mapTransactions: List<HomeMapTransactionUiModel> = emptyList(),
    val mapCenter: HomeMapCenterUiModel = HomeMapCenterUiModel(),
    val budgetRemaining: String = "No monthly budget yet",
    val budgetProgress: Float = 0f,
    val budgetWarningCount: Int = 0,
)

enum class HomeTimeframe {
    Week,
    Month,
}

data class HomeWalletUiModel(
    val id: String,
    val name: String,
    val balance: String,
    val subtitle: String,
    @DrawableRes val iconRes: Int,
    val accent: HomeAccent,
    val isPrimary: Boolean = false,
)

data class HomeQuickActionUiModel(
    val type: HomeQuickActionType,
    @DrawableRes val iconRes: Int,
)

enum class HomeQuickActionType {
    Expense,
    Income,
    ScanBill,
    Report,
}

data class HomeTransactionUiModel(
    val id: String,
    val title: String,
    val subtitle: String,
    val amount: String,
    val categoryIconKey: String,
    val isIncome: Boolean,
)

data class HomeMapTransactionUiModel(
    val id: String,
    val title: String,
    val dateText: String,
    val amountText: String,
    val typeText: String,
    val isIncome: Boolean,
    val latitude: Double,
    val longitude: Double,
)

data class HomeMapCenterUiModel(
    val latitude: Double = 16.0471,
    val longitude: Double = 108.2068,
    val isDeviceLocation: Boolean = false,
)

enum class HomeAccent {
    Purple,
    Blue,
    Pink,
    Green,
}

private val defaultQuickActions = listOf(
    HomeQuickActionUiModel(HomeQuickActionType.Expense, R.drawable.ic_home_send),
    HomeQuickActionUiModel(HomeQuickActionType.Income, R.drawable.ic_home_receive),
    HomeQuickActionUiModel(HomeQuickActionType.ScanBill, R.drawable.ic_home_scan_bill),
    HomeQuickActionUiModel(HomeQuickActionType.Report, R.drawable.ic_home_report),
)

private fun currentHomeMonth(): TimePeriodDate = TimePeriodDate.today()

fun formatHomeMonthLabel(year: Int, month: Int): String {
    val monthName = DateFormatSymbols
        .getInstance(Locale.ENGLISH)
        .shortMonths
        .getOrNull(month - 1)
        .orEmpty()
    return "$monthName $year"
}
