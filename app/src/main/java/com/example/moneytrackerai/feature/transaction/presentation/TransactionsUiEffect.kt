package com.example.moneytrackerai.feature.transaction.presentation

import com.example.moneytrackerai.core.common.result.AppError

sealed interface TransactionsUiEffect {
    data object NavigateToAddTransaction : TransactionsUiEffect
    data class NavigateToTransactionDetail(val transactionId: String) : TransactionsUiEffect
    data object OpenFilterSheet : TransactionsUiEffect
    data object OpenWalletFilter : TransactionsUiEffect
    data object OpenCategoryFilter : TransactionsUiEffect
    data object OpenDatePicker : TransactionsUiEffect
    data object OpenPeriodPicker : TransactionsUiEffect
    data object NavigateToAiChat : TransactionsUiEffect
    data class ShowError(val error: AppError) : TransactionsUiEffect
}
