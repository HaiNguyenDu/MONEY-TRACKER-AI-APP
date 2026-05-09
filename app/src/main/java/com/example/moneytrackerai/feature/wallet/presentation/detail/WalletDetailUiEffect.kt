package com.example.moneytrackerai.feature.wallet.presentation.detail

import com.example.moneytrackerai.shared.component.UiMessage

sealed interface WalletDetailUiEffect {
    data object NavigateBack : WalletDetailUiEffect
    data class NavigateToEditWallet(val walletId: String) : WalletDetailUiEffect
    data class NavigateToAddIncome(val walletId: String) : WalletDetailUiEffect
    data class NavigateToAddExpense(val walletId: String) : WalletDetailUiEffect
    data class NavigateToTransfer(val walletId: String) : WalletDetailUiEffect
    data class NavigateToWalletReport(val walletId: String) : WalletDetailUiEffect
    data class NavigateToTransactionDetail(val transactionId: String) : WalletDetailUiEffect
    data class NavigateToAllWalletTransactions(val walletId: String) : WalletDetailUiEffect
    data object NavigateToAiChat : WalletDetailUiEffect
    data class ShowSuccess(val message: UiMessage) : WalletDetailUiEffect
    data class ShowError(val message: UiMessage) : WalletDetailUiEffect
}
