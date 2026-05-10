package com.example.moneytrackerai.feature.transaction.presentation

import com.example.moneytrackerai.core.common.result.AppError
import com.example.moneytrackerai.feature.transaction.domain.model.TransactionPeriod

data class TransactionsUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val error: AppError? = null,
    val selectedPeriod: TransactionPeriod = TransactionPeriod.current(),
    val selectedTypeFilter: TransactionTypeFilter = TransactionTypeFilter.All,
    val searchQuery: String = "",
    val selectedWalletName: String? = null,
    val selectedCategoryName: String? = null,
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
