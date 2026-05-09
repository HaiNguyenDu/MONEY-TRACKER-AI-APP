package com.example.moneytrackerai.feature.wallet.presentation

import androidx.annotation.DrawableRes
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.common.result.AppError
import com.example.moneytrackerai.feature.wallet.domain.model.WalletType

data class WalletListUiState(
    val isLoading: Boolean = true,
    val wallets: List<WalletUiModel> = emptyList(),
    val totalVisibleBalance: String = "$0.00",
    val hiddenWalletCount: Int = 0,
    val error: AppError? = null,
) {
    val isEmpty: Boolean = !isLoading && error == null && wallets.isEmpty()
}

data class WalletUiModel(
    val id: String,
    val name: String,
    val balance: String,
    val currencyCode: String,
    val type: WalletType,
    val description: String?,
    val colorKey: String?,
    val isDefault: Boolean,
    val isExcluded: Boolean,
    val iconKey: String?,
    @DrawableRes val iconRes: Int = R.drawable.ic_wallet_cash,
)
