package com.example.moneytrackerai.feature.ai_chat.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.common.notification.AppNotification
import com.example.moneytrackerai.core.common.notification.AppNotificationType

@Composable
fun AiChatRoute(
    pendingImageUri: String?,
    editedTransactionDraftResult: String? = null,
    editedBudgetDraftResult: String? = null,
    onBackClick: () -> Unit,
    onOpenImagePicker: () -> Unit,
    onNavigateToTransactionDetail: (String) -> Unit,
    onNavigateToBudgetDetail: (String) -> Unit,
    onNavigateToTransactionDraftEdit: (String) -> Unit,
    onNavigateToBudgetDraftEdit: (String) -> Unit,
    onTransactionDraftEditResultConsumed: () -> Unit = {},
    onBudgetDraftEditResultConsumed: () -> Unit = {},
    onShowNotification: (AppNotification) -> Unit,
    viewModel: AiChatViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(pendingImageUri) {
        pendingImageUri
            ?.takeIf { it.isNotBlank() }
            ?.let { viewModel.onEvent(AiChatUiEvent.PendingBillImageReceived(it)) }
    }

    LaunchedEffect(editedTransactionDraftResult) {
        editedTransactionDraftResult
            ?.substringBefore(DraftEditResultSeparator)
            ?.takeIf { it.isNotBlank() }
            ?.let { draftId ->
                viewModel.onEvent(AiChatUiEvent.OnTransactionDraftEditReturned(draftId))
                onTransactionDraftEditResultConsumed()
            }
    }

    LaunchedEffect(editedBudgetDraftResult) {
        editedBudgetDraftResult
            ?.substringBefore(DraftEditResultSeparator)
            ?.takeIf { it.isNotBlank() }
            ?.let { draftId ->
                viewModel.onEvent(AiChatUiEvent.OnBudgetDraftEditReturned(draftId))
                onBudgetDraftEditResultConsumed()
            }
    }

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                AiChatUiEffect.NavigateBack -> onBackClick()
                AiChatUiEffect.OpenImagePicker -> onOpenImagePicker()
                is AiChatUiEffect.NavigateToTransactionDetail -> {
                    onNavigateToTransactionDetail(effect.transactionId)
                }
                is AiChatUiEffect.NavigateToBudgetDetail -> {
                    onNavigateToBudgetDetail(effect.budgetId)
                }
                is AiChatUiEffect.NavigateToTransactionDraftEdit -> {
                    onNavigateToTransactionDraftEdit(effect.draftId)
                }
                is AiChatUiEffect.NavigateToBudgetDraftEdit -> {
                    onNavigateToBudgetDraftEdit(effect.draftId)
                }
                is AiChatUiEffect.ShowMessage -> {
                    onShowNotification(
                        AppNotification(
                            type = effect.type,
                            title = context.getNotificationTitle(effect.type),
                            message = context.getString(effect.message.stringResId),
                        )
                    )
                }
            }
        }
    }

    AiChatScreen(
        uiState = uiState,
        onEvent = viewModel::onEvent,
    )
}

private fun android.content.Context.getNotificationTitle(type: AppNotificationType): String {
    val titleRes = when (type) {
        AppNotificationType.Success -> R.string.notification_success_title
        AppNotificationType.Error -> R.string.notification_error_title
        AppNotificationType.Warning -> R.string.notification_warning_title
        AppNotificationType.Info -> R.string.notification_info_title
    }
    return getString(titleRes)
}

private const val DraftEditResultSeparator = ":"
