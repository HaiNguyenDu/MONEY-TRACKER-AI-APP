package com.example.moneytrackerai.feature.wallet.presentation.add_edit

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
fun AddEditWalletRoute(
    walletId: String? = null,
    mode: WalletFormMode,
    onBackClick: () -> Unit,
    onWalletSaved: () -> Unit,
    onWalletDeleted: () -> Unit,
    onShowNotification: (AppNotification) -> Unit,
    onFirstWalletCreated: () -> Unit = onWalletSaved,
    viewModel: AddEditWalletViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val successTitle = stringResource(id = R.string.notification_success_title)
    val errorTitle = stringResource(id = R.string.notification_error_title)

    LaunchedEffect(viewModel, walletId, mode) {
        viewModel.effect.collect { effect ->
            when (effect) {
                AddEditWalletUiEffect.NavigateBack -> onBackClick()
                AddEditWalletUiEffect.NavigateToMain -> onFirstWalletCreated()
                AddEditWalletUiEffect.WalletSaved -> onWalletSaved()
                AddEditWalletUiEffect.WalletDeleted -> onWalletDeleted()
                is AddEditWalletUiEffect.ShowSuccess -> {
                    onShowNotification(
                        AppNotification(
                            type = AppNotificationType.Success,
                            title = successTitle,
                            message = context.getString(effect.message.stringResId),
                        )
                    )
                }
                is AddEditWalletUiEffect.ShowError -> {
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

    AddEditWalletScreen(
        uiState = uiState,
        onEvent = viewModel::onEvent,
    )
}
