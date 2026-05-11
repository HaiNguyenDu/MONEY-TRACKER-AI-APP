package com.example.moneytrackerai.feature.transaction.presentation.detail

sealed interface TransactionDetailUiEvent {
    data object OnBackClick : TransactionDetailUiEvent
    data object OnEditClick : TransactionDetailUiEvent
    data object OnRetryClick : TransactionDetailUiEvent
    data object OnDeleteClick : TransactionDetailUiEvent
    data object OnConfirmDeleteClick : TransactionDetailUiEvent
    data object OnDismissDeleteDialog : TransactionDetailUiEvent
    data object OnViewBillClick : TransactionDetailUiEvent
    data object OnAskAiClick : TransactionDetailUiEvent
}
