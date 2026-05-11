package com.example.moneytrackerai.feature.transaction.presentation.detail

import android.content.Intent
import android.net.Uri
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
fun TransactionDetailRoute(
    onBackClick: () -> Unit,
    onEditClick: (String) -> Unit,
    onAskAiClick: (String) -> Unit,
    onDeleted: () -> Unit,
    onShowNotification: (AppNotification) -> Unit,
    viewModel: TransactionDetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val successTitle = stringResource(id = R.string.notification_success_title)
    val errorTitle = stringResource(id = R.string.notification_error_title)
    val infoTitle = stringResource(id = R.string.notification_info_title)

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                TransactionDetailUiEffect.NavigateBack -> onBackClick()
                is TransactionDetailUiEffect.NavigateToEditTransaction -> onEditClick(effect.transactionId)
                is TransactionDetailUiEffect.NavigateToAiChat -> onAskAiClick(effect.transactionId)
                is TransactionDetailUiEffect.OpenImage -> {
                    runCatching {
                        context.startActivity(
                            Intent(Intent.ACTION_VIEW, Uri.parse(effect.url))
                        )
                    }.onFailure {
                        onShowNotification(
                            AppNotification(
                                type = AppNotificationType.Error,
                                title = errorTitle,
                                message = context.getString(R.string.transaction_detail_open_image_failed),
                            )
                        )
                    }
                }
                is TransactionDetailUiEffect.ShowMessage -> {
                    onShowNotification(
                        AppNotification(
                            type = AppNotificationType.Info,
                            title = infoTitle,
                            message = context.getString(effect.message.stringResId),
                        )
                    )
                }
                is TransactionDetailUiEffect.ShowErrorMessage -> {
                    onShowNotification(
                        AppNotification(
                            type = AppNotificationType.Error,
                            title = errorTitle,
                            message = context.getString(effect.message.stringResId),
                        )
                    )
                }
                TransactionDetailUiEffect.TransactionDeleted -> {
                    onShowNotification(
                        AppNotification(
                            type = AppNotificationType.Success,
                            title = successTitle,
                            message = context.getString(R.string.notification_transaction_deleted),
                        )
                    )
                    onDeleted()
                }
            }
        }
    }

    TransactionDetailScreen(
        uiState = uiState,
        onEvent = viewModel::onEvent,
    )
}
