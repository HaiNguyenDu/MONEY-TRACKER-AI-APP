package com.example.moneytrackerai.feature.wallet.presentation.add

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
fun AddWalletRoute(
    onNavigateBack: () -> Unit,
    onNavigateToMain: () -> Unit,
    onShowNotification: (AppNotification) -> Unit,
    viewModel: AddWalletViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val successTitle = stringResource(id = R.string.notification_success_title)

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                AddWalletUiEffect.NavigateBack -> onNavigateBack()
                AddWalletUiEffect.NavigateToMain -> onNavigateToMain()
                is AddWalletUiEffect.ShowMessage -> {
                    onShowNotification(
                        AppNotification(
                            type = AppNotificationType.Success,
                            title = successTitle,
                            message = context.getString(effect.message.stringResId),
                        )
                    )
                }
            }
        }
    }

    AddWalletScreen(
        uiState = uiState,
        onEvent = viewModel::onEvent,
    )
}
