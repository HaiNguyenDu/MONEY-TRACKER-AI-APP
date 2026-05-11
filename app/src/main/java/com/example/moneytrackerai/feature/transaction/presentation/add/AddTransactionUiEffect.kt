package com.example.moneytrackerai.feature.transaction.presentation.add

import com.example.moneytrackerai.core.common.result.AppError

sealed interface AddTransactionUiEffect {
    data object NavigateBack : AddTransactionUiEffect
    data object OpenCurrencyPicker : AddTransactionUiEffect
    data object OpenDateTimePicker : AddTransactionUiEffect
    data object OpenAttachmentOptions : AddTransactionUiEffect
    data object OpenLocationPicker : AddTransactionUiEffect
    data object NavigateAfterSave : AddTransactionUiEffect
    data class NavigateToTransactionDetail(val transactionId: String) : AddTransactionUiEffect
    data object ShowSuccess : AddTransactionUiEffect
    data class ShowError(val error: AppError) : AddTransactionUiEffect
}
