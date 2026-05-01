package com.example.moneytrackerai.feature.wallet.presentation.detail

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.common.notification.AppNotification
import com.example.moneytrackerai.core.common.notification.AppNotificationType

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
    viewModel: WalletDetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val successTitle = stringResource(id = R.string.notification_success_title)
    val errorTitle = stringResource(id = R.string.notification_error_title)

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                WalletDetailUiEffect.NavigateBack -> onBackClick()
                is WalletDetailUiEffect.NavigateToEditWallet -> onNavigateToEditWallet(effect.walletId)
                is WalletDetailUiEffect.NavigateToAddIncome -> onNavigateToAddIncome(effect.walletId)
                is WalletDetailUiEffect.NavigateToAddExpense -> onNavigateToAddExpense(effect.walletId)
                is WalletDetailUiEffect.NavigateToTransfer -> onNavigateToTransfer(effect.walletId)
                is WalletDetailUiEffect.NavigateToWalletReport -> onNavigateToWalletReport(effect.walletId)
                is WalletDetailUiEffect.NavigateToTransactionDetail -> {
                    onNavigateToTransactionDetail(effect.transactionId)
                }
                is WalletDetailUiEffect.NavigateToAllWalletTransactions -> {
                    onNavigateToAllWalletTransactions(effect.walletId)
                }
                WalletDetailUiEffect.NavigateToAiChat -> onNavigateToAiChat()
                is WalletDetailUiEffect.ShowSuccess -> {
                    onShowNotification(
                        AppNotification(
                            type = AppNotificationType.Success,
                            title = successTitle,
                            message = context.getString(effect.message.stringResId),
                        )
                    )
                }
                is WalletDetailUiEffect.ShowError -> {
                    onShowNotification(
                        AppNotification(
                            type = AppNotificationType.Error,
                            title = errorTitle,
                            message = context.getString(effect.message.stringResId),
                        )
                    )
                }
            }
        }
    }

    WalletDetailScreen(
        uiState = uiState,
        onEvent = viewModel::onEvent,
    )
}
