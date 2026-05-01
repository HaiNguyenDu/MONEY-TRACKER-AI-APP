package com.example.moneytrackerai.feature.wallet.presentation.add_edit

import com.example.moneytrackerai.shared.component.UiMessage

sealed interface AddEditWalletUiEffect {
    data object NavigateBack : AddEditWalletUiEffect
    data object NavigateToMain : AddEditWalletUiEffect
    data object WalletSaved : AddEditWalletUiEffect
    data object WalletDeleted : AddEditWalletUiEffect
    data class ShowSuccess(val message: UiMessage) : AddEditWalletUiEffect
    data class ShowError(val message: UiMessage) : AddEditWalletUiEffect
}
