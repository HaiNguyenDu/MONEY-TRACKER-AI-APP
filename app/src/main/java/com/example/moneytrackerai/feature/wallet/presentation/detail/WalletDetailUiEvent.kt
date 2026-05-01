package com.example.moneytrackerai.feature.wallet.presentation.detail

sealed interface WalletDetailUiEvent {
    data object OnBackClick : WalletDetailUiEvent
    data object OnEditClick : WalletDetailUiEvent
    data object OnRetryClick : WalletDetailUiEvent
    data object OnAddIncomeClick : WalletDetailUiEvent
    data object OnAddExpenseClick : WalletDetailUiEvent
    data object OnTransferClick : WalletDetailUiEvent
    data object OnReportClick : WalletDetailUiEvent
    data object OnInsightClick : WalletDetailUiEvent
    data object OnAskAiClick : WalletDetailUiEvent
    data object OnSeeAllTransactionsClick : WalletDetailUiEvent
    data class OnTransactionClick(val transactionId: String) : WalletDetailUiEvent
    data object OnDeleteWalletClick : WalletDetailUiEvent
    data object OnConfirmDeleteWallet : WalletDetailUiEvent
    data object OnDismissDeleteDialog : WalletDetailUiEvent
    data object OnDismissInlineMessage : WalletDetailUiEvent
}
