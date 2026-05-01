package com.example.moneytrackerai.feature.wallet.presentation.add

import com.example.moneytrackerai.core.common.result.AppError
import com.example.moneytrackerai.feature.wallet.domain.model.WalletCurrency
import com.example.moneytrackerai.feature.wallet.domain.model.WalletIcon
import com.example.moneytrackerai.feature.wallet.domain.model.WalletType
import com.example.moneytrackerai.shared.component.UiMessage
import java.math.BigDecimal

data class AddWalletUiState(
    val name: String = "",
    val selectedType: WalletType = WalletType.Cash,
    val selectedCurrency: WalletCurrency = WalletCurrency.VND,
    val initialBalance: String = "0",
    val selectedIcon: WalletIcon = WalletIcon.Cash,
    val selectedColorKey: String = WalletThemeColor.Purple.key,
    val isDefault: Boolean = false,
    val isExcludedFromReport: Boolean = false,
    val description: String = "",
    val isLoading: Boolean = false,
    val isFirstWalletSetup: Boolean = false,
    val nameError: UiMessage? = null,
    val balanceError: UiMessage? = null,
    val generalError: AppError? = null,
) {
    val parsedBalance: BigDecimal?
        get() = initialBalance.trim().takeIf { it.isNotEmpty() }?.let {
            runCatching { BigDecimal(it) }.getOrNull()
        }

    val isSubmitEnabled: Boolean
        get() = name.isNotBlank() && parsedBalance?.let { it >= BigDecimal.ZERO } == true && !isLoading
}

enum class WalletThemeColor(val key: String) {
    Purple("purple"),
    Pink("pink"),
    Blue("blue"),
    Green("green"),
    Orange("orange"),
    Amber("amber");

    companion object {
        fun fromKey(key: String): WalletThemeColor {
            return entries.firstOrNull { it.key == key } ?: Purple
        }
    }
}
