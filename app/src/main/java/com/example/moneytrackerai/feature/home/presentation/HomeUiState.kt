package com.example.moneytrackerai.feature.home.presentation

import androidx.annotation.DrawableRes
import com.example.moneytrackerai.R
import com.example.moneytrackerai.shared.component.timeperiod.TimePeriodDate
import java.text.DateFormatSymbols
import java.util.Locale

data class HomeUiState(
    val userName: String = "Sarah Jenkins",
    val totalBalance: String = "$24,562.00",
    val income: String = "$8,450.00",
    val expense: String = "$3,210.00",
    val selectedTimeframe: HomeTimeframe = HomeTimeframe.Month,
    val selectedMonthYear: Int = currentHomeMonth().year,
    val selectedMonth: Int = currentHomeMonth().month,
    val monthLabel: String = formatHomeMonthLabel(selectedMonthYear, selectedMonth),
    val isTimePeriodPickerVisible: Boolean = false,
    val wallets: List<HomeWalletUiModel> = defaultWallets,
    val quickActions: List<HomeQuickActionUiModel> = defaultQuickActions,
    val transactions: List<HomeTransactionUiModel> = defaultTransactions,
    val budgetRemaining: String = "$850 remaining",
    val budgetProgress: Float = 0.75f,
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
    More,
}

data class HomeTransactionUiModel(
    val id: String,
    val title: String,
    val subtitle: String,
    val amount: String,
    val categoryIconKey: String,
    val isIncome: Boolean,
)

enum class HomeAccent {
    Purple,
    Blue,
    Pink,
    Green,
}

private val defaultWallets = listOf(
    HomeWalletUiModel(
        id = "main-checking",
        name = "Main Checking",
        balance = "$12,450.00",
        subtitle = "**** 3294",
        iconRes = R.drawable.ic_wallet_card,
        accent = HomeAccent.Purple,
        isPrimary = true,
    ),
    HomeWalletUiModel(
        id = "savings",
        name = "Savings",
        balance = "$12,112.00",
        subtitle = "**** 8821",
        iconRes = R.drawable.ic_wallet_savings,
        accent = HomeAccent.Blue,
    ),
    HomeWalletUiModel(
        id = "cash-wallet",
        name = "Cash Wallet",
        balance = "$540.00",
        subtitle = "Cash",
        iconRes = R.drawable.ic_wallet_cash,
        accent = HomeAccent.Green,
    ),
    HomeWalletUiModel(
        id = "travel-wallet",
        name = "Travel Wallet",
        balance = "$2,300.00",
        subtitle = "Travel",
        iconRes = R.drawable.ic_category_travel,
        accent = HomeAccent.Pink,
    ),
)

private val defaultQuickActions = listOf(
    HomeQuickActionUiModel(HomeQuickActionType.Expense, R.drawable.ic_home_send),
    HomeQuickActionUiModel(HomeQuickActionType.Income, R.drawable.ic_home_receive),
    HomeQuickActionUiModel(HomeQuickActionType.ScanBill, R.drawable.ic_home_scan_bill),
    HomeQuickActionUiModel(HomeQuickActionType.More, R.drawable.ic_home_more),
)

private val defaultTransactions = listOf(
    HomeTransactionUiModel(
        id = "whole-foods",
        title = "Whole Foods",
        subtitle = "Today, 10:24 AM",
        amount = "-$45.00",
        categoryIconKey = "groceries",
        isIncome = false,
    ),
    HomeTransactionUiModel(
        id = "salary",
        title = "Salary",
        subtitle = "Yesterday, 09:00 AM",
        amount = "+$4,250.00",
        categoryIconKey = "salary",
        isIncome = true,
    ),
    HomeTransactionUiModel(
        id = "uber-ride",
        title = "Uber Ride",
        subtitle = "Yesterday, 18:30 PM",
        amount = "-$24.50",
        categoryIconKey = "transportation",
        isIncome = false,
    ),
    HomeTransactionUiModel(
        id = "netflix",
        title = "Netflix",
        subtitle = "Apr 24",
        amount = "-$12.99",
        categoryIconKey = "subscriptions",
        isIncome = false,
    ),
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
