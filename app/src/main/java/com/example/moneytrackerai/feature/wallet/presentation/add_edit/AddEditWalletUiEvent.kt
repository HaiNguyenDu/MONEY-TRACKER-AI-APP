package com.example.moneytrackerai.feature.wallet.presentation.add_edit

import com.example.moneytrackerai.feature.wallet.domain.model.WalletCurrency
import com.example.moneytrackerai.feature.wallet.domain.model.WalletIcon
import com.example.moneytrackerai.feature.wallet.domain.model.WalletType

sealed interface AddEditWalletUiEvent {
    data object OnBackClick : AddEditWalletUiEvent
    data object OnCancelClick : AddEditWalletUiEvent
    data class OnNameChanged(val value: String) : AddEditWalletUiEvent
    data class OnBalanceChanged(val value: String) : AddEditWalletUiEvent
    data class OnCurrencyChanged(val currency: WalletCurrency) : AddEditWalletUiEvent
    data class OnDescriptionChanged(val value: String) : AddEditWalletUiEvent
    data class OnWalletTypeSelected(val type: WalletType) : AddEditWalletUiEvent
    data class OnColorSelected(val colorKey: String) : AddEditWalletUiEvent
    data class OnIconSelected(val icon: WalletIcon) : AddEditWalletUiEvent
    data class OnDefaultChanged(val isDefault: Boolean) : AddEditWalletUiEvent
    data class OnExcludedChanged(val isExcluded: Boolean) : AddEditWalletUiEvent
    data object OnSaveClick : AddEditWalletUiEvent
    data object OnDeleteClick : AddEditWalletUiEvent
    data object OnConfirmDeleteClick : AddEditWalletUiEvent
    data object OnDismissDeleteDialog : AddEditWalletUiEvent
    data object OnDismissError : AddEditWalletUiEvent
}
