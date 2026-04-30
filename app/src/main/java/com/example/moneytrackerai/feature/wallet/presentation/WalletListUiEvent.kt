package com.example.moneytrackerai.feature.wallet.presentation

sealed interface WalletListUiEvent {
    data object OnBackClick : WalletListUiEvent
    data object OnAddWalletClick : WalletListUiEvent
    data class OnWalletClick(val walletId: String) : WalletListUiEvent
    data object OnRetryClick : WalletListUiEvent
}
