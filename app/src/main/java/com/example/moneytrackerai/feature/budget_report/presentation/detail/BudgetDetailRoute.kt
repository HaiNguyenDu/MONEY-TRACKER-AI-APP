package com.example.moneytrackerai.feature.budget_report.presentation.detail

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
fun BudgetDetailRoute(
    onBackClick: () -> Unit,
    onEditClick: (String) -> Unit,
    onAddTransactionClick: () -> Unit,
    onSeeAllTransactionsClick: () -> Unit,
    onAskAiClick: () -> Unit,
    onDeleted: () -> Unit,
    onShowNotification: (AppNotification) -> Unit,
    viewModel: BudgetDetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val successTitle = stringResource(id = R.string.notification_success_title)
    val infoTitle = stringResource(id = R.string.notification_info_title)

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                BudgetDetailUiEffect.NavigateBack -> onBackClick()
                is BudgetDetailUiEffect.NavigateToEditBudget -> onEditClick(effect.budgetId)
                BudgetDetailUiEffect.NavigateToAddTransaction -> onAddTransactionClick()
                BudgetDetailUiEffect.NavigateToBudgetTransactions -> onSeeAllTransactionsClick()
                BudgetDetailUiEffect.NavigateToAiChat -> onAskAiClick()
                is BudgetDetailUiEffect.ShowMessage -> {
                    onShowNotification(
                        AppNotification(
                            type = if (effect.message == com.example.moneytrackerai.shared.component.UiMessage.BudgetDeleted) {
                                AppNotificationType.Success
                            } else {
                                AppNotificationType.Info
                            },
                            title = if (effect.message == com.example.moneytrackerai.shared.component.UiMessage.BudgetDeleted) {
                                successTitle
                            } else {
                                infoTitle
                            },
                            message = context.getString(effect.message.stringResId),
                        )
                    )
                    if (effect.message == com.example.moneytrackerai.shared.component.UiMessage.BudgetDeleted) {
                        onDeleted()
                    }
                }
            }
        }
    }

    BudgetDetailScreen(
        uiState = uiState,
        onEvent = viewModel::onEvent,
    )
}
