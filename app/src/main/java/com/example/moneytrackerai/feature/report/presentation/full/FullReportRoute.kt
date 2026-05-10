package com.example.moneytrackerai.feature.report.presentation.full

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.common.notification.AppNotification
import com.example.moneytrackerai.core.common.notification.AppNotificationType

@Composable
fun FullReportRoute(
    onBackClick: () -> Unit,
    onAskAiClick: () -> Unit,
    onAddTransactionClick: () -> Unit,
    onShowNotification: (AppNotification) -> Unit = {},
    viewModel: FullReportViewModel = hiltViewModel(),
) {
    val uiState = viewModel.uiState.collectAsStateWithLifecycle()
    val infoTitle = stringResource(id = R.string.notification_info_title)
    val errorTitle = stringResource(id = R.string.notification_error_title)
    val exportComingSoonMessage = stringResource(id = R.string.full_report_export_coming_soon)

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                FullReportUiEffect.NavigateBack -> onBackClick()
                FullReportUiEffect.NavigateToAiChat -> onAskAiClick()
                FullReportUiEffect.NavigateToAddTransaction -> onAddTransactionClick()
                FullReportUiEffect.ShowExportComingSoon -> {
                    onShowNotification(
                        AppNotification(
                            type = AppNotificationType.Info,
                            title = infoTitle,
                            message = exportComingSoonMessage,
                        )
                    )
                }
                is FullReportUiEffect.ShowError -> {
                    onShowNotification(
                        AppNotification(
                            type = AppNotificationType.Error,
                            title = errorTitle,
                            message = effect.message,
                        )
                    )
                }
            }
        }
    }

    FullReportScreen(
        uiState = uiState.value,
        onEvent = viewModel::onEvent,
    )
}
