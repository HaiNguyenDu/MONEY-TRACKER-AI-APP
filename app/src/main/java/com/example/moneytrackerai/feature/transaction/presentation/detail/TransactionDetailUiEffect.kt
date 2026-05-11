package com.example.moneytrackerai.feature.transaction.presentation.detail

import com.example.moneytrackerai.shared.component.UiMessage

sealed interface TransactionDetailUiEffect {
    data object NavigateBack : TransactionDetailUiEffect
    data class NavigateToEditTransaction(val transactionId: String) : TransactionDetailUiEffect
    data class NavigateToAiChat(val transactionId: String) : TransactionDetailUiEffect
    data class OpenImage(val url: String) : TransactionDetailUiEffect
    data class ShowMessage(val message: UiMessage) : TransactionDetailUiEffect
    data class ShowErrorMessage(val message: UiMessage) : TransactionDetailUiEffect
    data object TransactionDeleted : TransactionDetailUiEffect
}
