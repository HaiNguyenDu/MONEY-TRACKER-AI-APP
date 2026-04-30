package com.example.moneytrackerai.feature.wallet.presentation

sealed interface WalletListUiEffect {
    data object NavigateBack : WalletListUiEffect
    data object NavigateToAddWallet : WalletListUiEffect
    data class NavigateToWalletDetail(val walletId: String) : WalletListUiEffect
}
