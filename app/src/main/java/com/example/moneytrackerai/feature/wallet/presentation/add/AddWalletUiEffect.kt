package com.example.moneytrackerai.feature.wallet.presentation.add

import com.example.moneytrackerai.shared.component.UiMessage

sealed interface AddWalletUiEffect {
    data object NavigateBack : AddWalletUiEffect
    data object NavigateToMain : AddWalletUiEffect
    data class ShowMessage(val message: UiMessage) : AddWalletUiEffect
}
