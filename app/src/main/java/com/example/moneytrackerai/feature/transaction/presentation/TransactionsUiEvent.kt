package com.example.moneytrackerai.feature.transaction.presentation

sealed interface TransactionsUiEvent {
    data object OnAddTransactionClick : TransactionsUiEvent
    data object OnFilterClick : TransactionsUiEvent
    data object OnPreviousPeriodClick : TransactionsUiEvent
    data object OnNextPeriodClick : TransactionsUiEvent
    data object OnPeriodClick : TransactionsUiEvent
    data class OnSearchChanged(val query: String) : TransactionsUiEvent
    data class OnTypeFilterSelected(val filter: TransactionTypeFilter) : TransactionsUiEvent
    data object OnWalletFilterClick : TransactionsUiEvent
    data object OnCategoryFilterClick : TransactionsUiEvent
    data object OnDateFilterClick : TransactionsUiEvent
    data object OnSortFilterClick : TransactionsUiEvent
    data object OnMoreFiltersClick : TransactionsUiEvent
    data class OnWalletFilterApplied(val walletId: String?) : TransactionsUiEvent
    data object OnWalletFilterCleared : TransactionsUiEvent
    data class OnCategoryFilterApplied(val categoryId: String) : TransactionsUiEvent
    data object OnCategoryFilterCleared : TransactionsUiEvent
    data class OnDateFilterApplied(val startDate: com.example.moneytrackerai.shared.component.timeperiod.TimePeriodDate, val endDate: com.example.moneytrackerai.shared.component.timeperiod.TimePeriodDate) : TransactionsUiEvent
    data object OnDateFilterCleared : TransactionsUiEvent
    data class OnSortFilterApplied(val sortOption: TransactionSortOption) : TransactionsUiEvent
    data object OnFilterSheetDismissed : TransactionsUiEvent
    data object OnRetryLoadWallets : TransactionsUiEvent
    data object OnRetryLoadCategories : TransactionsUiEvent
    data class OnTransactionClick(val transactionId: String) : TransactionsUiEvent
    data object OnRetryClick : TransactionsUiEvent
    data object OnRefresh : TransactionsUiEvent
    data object OnLoadMore : TransactionsUiEvent
    data object OnClearFiltersClick : TransactionsUiEvent
    data object OnAskAiClick : TransactionsUiEvent
}
