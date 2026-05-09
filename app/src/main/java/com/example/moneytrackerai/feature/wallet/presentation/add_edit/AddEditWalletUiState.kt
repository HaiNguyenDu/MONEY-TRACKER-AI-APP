package com.example.moneytrackerai.feature.wallet.presentation.add_edit

import com.example.moneytrackerai.core.common.result.AppError
import com.example.moneytrackerai.feature.wallet.domain.model.WalletCurrency
import com.example.moneytrackerai.feature.wallet.domain.model.WalletIcon
import com.example.moneytrackerai.feature.wallet.domain.model.WalletType
import com.example.moneytrackerai.shared.component.UiMessage
import java.math.BigDecimal

data class AddEditWalletUiState(
    val mode: WalletFormMode = WalletFormMode.Add,
    val walletId: String? = null,
    val isFirstWalletSetup: Boolean = false,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isDeleting: Boolean = false,
    val name: String = "",
    val balance: String = "0",
    val currency: WalletCurrency = WalletCurrency.VND,
    val description: String = "",
    val type: WalletType = WalletType.Cash,
    val selectedColorKey: String = "purple",
    val selectedIcon: WalletIcon = WalletIcon.Cash,
    val isDefault: Boolean = false,
    val isExcluded: Boolean = false,
    val nameError: UiMessage? = null,
    val balanceError: UiMessage? = null,
    val generalError: AppError? = null,
    val inlineMessage: UiMessage? = null,
    val showDeleteConfirmDialog: Boolean = false,
) {
    val parsedBalance: BigDecimal?
        get() = balance.trim().takeIf { it.isNotEmpty() }?.let {
            runCatching { BigDecimal(it.replace(",", "")) }.getOrNull()
        }

    val isSaveEnabled: Boolean
        get() = name.isNotBlank() &&
            parsedBalance?.let { it >= BigDecimal.ZERO } == true &&
            !isLoading &&
            !isSaving &&
            !isDeleting

    val isEditMode: Boolean
        get() = mode == WalletFormMode.Edit
}
