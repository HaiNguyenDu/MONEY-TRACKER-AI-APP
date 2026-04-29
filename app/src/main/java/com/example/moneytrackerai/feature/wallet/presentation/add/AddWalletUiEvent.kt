package com.example.moneytrackerai.feature.wallet.presentation.add

import com.example.moneytrackerai.feature.wallet.domain.model.WalletCurrency
import com.example.moneytrackerai.feature.wallet.domain.model.WalletIcon
import com.example.moneytrackerai.feature.wallet.domain.model.WalletType

sealed interface AddWalletUiEvent {
    data class OnNameChanged(val value: String) : AddWalletUiEvent
    data class OnTypeSelected(val type: WalletType) : AddWalletUiEvent
    data class OnCurrencySelected(val currency: WalletCurrency) : AddWalletUiEvent
    data class OnInitialBalanceChanged(val value: String) : AddWalletUiEvent
    data class OnIconSelected(val icon: WalletIcon) : AddWalletUiEvent
    data class OnColorSelected(val colorKey: String) : AddWalletUiEvent
    data class OnDefaultChanged(val isDefault: Boolean) : AddWalletUiEvent
    data class OnExcludeFromReportChanged(val isExcluded: Boolean) : AddWalletUiEvent
    data class OnDescriptionChanged(val value: String) : AddWalletUiEvent
    data object OnSubmitClick : AddWalletUiEvent
    data object OnBackClick : AddWalletUiEvent
}
