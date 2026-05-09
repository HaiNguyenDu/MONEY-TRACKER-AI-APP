package com.example.moneytrackerai.feature.wallet.presentation

import androidx.compose.runtime.Composable
import com.example.moneytrackerai.core.common.notification.AppNotification
import com.example.moneytrackerai.feature.wallet.presentation.detail.WalletDetailRoute as WalletDetailRouteContent

@Composable
fun WalletDetailRoute(
    walletId: String,
    onBackClick: () -> Unit,
    onNavigateToEditWallet: (String) -> Unit,
    onNavigateToAddIncome: (String) -> Unit,
    onNavigateToAddExpense: (String) -> Unit,
    onNavigateToTransfer: (String) -> Unit,
    onNavigateToWalletReport: (String) -> Unit,
    onNavigateToTransactionDetail: (String) -> Unit,
    onNavigateToAllWalletTransactions: (String) -> Unit,
    onNavigateToAiChat: () -> Unit,
    onShowNotification: (AppNotification) -> Unit,
) {
    WalletDetailRouteContent(
        walletId = walletId,
        onBackClick = onBackClick,
        onNavigateToEditWallet = onNavigateToEditWallet,
        onNavigateToAddIncome = onNavigateToAddIncome,
        onNavigateToAddExpense = onNavigateToAddExpense,
        onNavigateToTransfer = onNavigateToTransfer,
        onNavigateToWalletReport = onNavigateToWalletReport,
        onNavigateToTransactionDetail = onNavigateToTransactionDetail,
        onNavigateToAllWalletTransactions = onNavigateToAllWalletTransactions,
        onNavigateToAiChat = onNavigateToAiChat,
        onShowNotification = onShowNotification,
    )
}
