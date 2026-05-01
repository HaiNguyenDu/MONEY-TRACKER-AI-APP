package com.example.moneytrackerai.feature.wallet.presentation.detail

import com.example.moneytrackerai.core.common.result.AppError
import com.example.moneytrackerai.feature.wallet.presentation.WalletUiModel
import com.example.moneytrackerai.shared.component.UiMessage

data class WalletDetailUiState(
    val walletId: String = "",
    val isLoading: Boolean = true,
    val isDeleting: Boolean = false,
    val wallet: WalletUiModel? = null,
    val stats: List<WalletDetailStatUiModel> = emptyList(),
    val recentTransactions: List<WalletRecentTransactionUiModel> = emptyList(),
    val error: AppError? = null,
    val inlineMessage: UiMessage? = null,
    val showDeleteConfirmation: Boolean = false,
) {
    val hasWallet: Boolean = wallet != null && !isLoading && error == null
}

data class WalletDetailStatUiModel(
    val type: WalletDetailStatType,
    val label: String,
    val value: String,
)

enum class WalletDetailStatType {
    Income,
    Expense,
    Net,
}

data class WalletRecentTransactionUiModel(
    val id: String,
    val title: String,
    val subtitle: String,
    val amount: String,
    val type: WalletTransactionType,
    val iconKey: String,
)

enum class WalletTransactionType {
    Income,
    Expense,
}
