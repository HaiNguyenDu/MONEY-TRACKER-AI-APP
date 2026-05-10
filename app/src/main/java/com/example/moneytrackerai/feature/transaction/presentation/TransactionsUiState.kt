package com.example.moneytrackerai.feature.transaction.presentation

import com.example.moneytrackerai.core.common.result.AppError
import com.example.moneytrackerai.feature.transaction.domain.model.TransactionPeriod
import com.example.moneytrackerai.feature.wallet.domain.model.WalletType
import com.example.moneytrackerai.shared.component.category.CategoryPickerUiModel
import com.example.moneytrackerai.shared.component.timeperiod.TimePeriodDate

data class TransactionsUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val error: AppError? = null,
    val selectedPeriod: TransactionPeriod = TransactionPeriod.current(),
    val selectedTypeFilter: TransactionTypeFilter = TransactionTypeFilter.All,
    val searchQuery: String = "",
    val selectedWalletId: String? = null,
    val selectedWalletName: String? = null,
    val selectedCategoryId: String? = null,
    val selectedCategoryName: String? = null,
    val selectedDateRange: TransactionDateRangeFilter? = null,
    val selectedDateLabel: String? = null,
    val selectedSortOption: TransactionSortOption = TransactionSortOption.NewestFirst,
    val isWalletFilterVisible: Boolean = false,
    val isCategoryFilterVisible: Boolean = false,
    val isDateFilterVisible: Boolean = false,
    val isSortFilterVisible: Boolean = false,
    val walletsForFilter: List<WalletFilterUiModel> = emptyList(),
    val isLoadingWallets: Boolean = false,
    val walletFilterError: AppError? = null,
    val categoryTreeForFilter: List<CategoryPickerUiModel> = emptyList(),
    val isLoadingCategories: Boolean = false,
    val categoryFilterError: AppError? = null,
    val incomeTotal: String = "0 VND",
    val expenseTotal: String = "0 VND",
    val netBalance: String = "0 VND",
    val isNetPositive: Boolean = true,
    val aiInsight: String = "",
    val groups: List<TransactionDateGroupUiModel> = emptyList(),
    val activeFilterCount: Int = 0,
    val isLoadingMore: Boolean = false,
    val canLoadMore: Boolean = false,
) {
    val isEmpty: Boolean
        get() = !isLoading && error == null && groups.all { it.transactions.isEmpty() }
}

enum class TransactionTypeFilter {
    All,
    Income,
    Expense,
}

enum class TransactionSortOption(
    val sortBy: String,
    val sortOrder: String,
) {
    NewestFirst("date", "desc"),
    OldestFirst("date", "asc"),
    AmountHighToLow("amount", "desc"),
    AmountLowToHigh("amount", "asc"),
}

data class TransactionDateRangeFilter(
    val startDate: TimePeriodDate,
    val endDate: TimePeriodDate,
    val startIso: String,
    val endIso: String,
)

data class WalletFilterUiModel(
    val id: String,
    val name: String,
    val type: WalletType,
    val balanceText: String?,
    val currencyCode: String,
    val colorKey: String? = null,
    val isDefault: Boolean = false,
)

data class TransactionDateGroupUiModel(
    val label: String,
    val transactions: List<TransactionUiModel>,
)

data class TransactionUiModel(
    val id: String,
    val title: String,
    val subtitle: String,
    val note: String?,
    val amount: String,
    val isIncome: Boolean,
    val categoryIconKey: String?,
    val displayTime: String,
    val hasLocation: Boolean,
    val hasAttachment: Boolean,
    val isExcludedFromReport: Boolean,
)
