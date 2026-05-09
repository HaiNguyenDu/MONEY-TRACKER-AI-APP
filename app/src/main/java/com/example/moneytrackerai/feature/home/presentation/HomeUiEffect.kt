package com.example.moneytrackerai.feature.home.presentation

import com.example.moneytrackerai.core.common.result.AppError

sealed interface HomeUiEffect {
    data object NavigateNotifications : HomeUiEffect
    data object NavigateWallets : HomeUiEffect
    data object NavigateAddTransaction : HomeUiEffect
    data object NavigateScanBill : HomeUiEffect
    data object NavigateAiChat : HomeUiEffect
    data object NavigateReports : HomeUiEffect
    data class NavigateTransactionDetail(val transactionId: String) : HomeUiEffect
    data object NavigateMap : HomeUiEffect
    data class ShowError(val error: AppError) : HomeUiEffect
}
