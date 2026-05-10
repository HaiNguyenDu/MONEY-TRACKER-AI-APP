package com.example.moneytrackerai.feature.home.presentation

sealed interface HomeUiEvent {
    data object OnNotificationClick : HomeUiEvent
    data object OnRefresh : HomeUiEvent
    data object OnRetryClick : HomeUiEvent
    data object OnPreviousPeriodClick : HomeUiEvent
    data object OnNextPeriodClick : HomeUiEvent
    data class OnTimeframeSelected(val timeframe: HomeTimeframe) : HomeUiEvent
    data object OnMonthClick : HomeUiEvent
    data object OnTimePeriodPickerDismiss : HomeUiEvent
    data object OnTimePeriodPickerClear : HomeUiEvent
    data class OnMonthPickerApplied(val year: Int, val month: Int) : HomeUiEvent
    data class OnQuickActionClick(val actionType: HomeQuickActionType) : HomeUiEvent
    data class OnWalletClick(val walletId: String) : HomeUiEvent
    data object OnSeeAllWalletsClick : HomeUiEvent
    data object OnInsightClick : HomeUiEvent
    data object OnViewFullReportClick : HomeUiEvent
    data object OnSeeAllTransactionsClick : HomeUiEvent
    data class OnTransactionClick(val transactionId: String) : HomeUiEvent
    data object OnViewFullMapClick : HomeUiEvent
}
