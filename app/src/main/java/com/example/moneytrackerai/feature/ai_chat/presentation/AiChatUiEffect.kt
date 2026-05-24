package com.example.moneytrackerai.feature.ai_chat.presentation

import com.example.moneytrackerai.core.common.notification.AppNotificationType
import com.example.moneytrackerai.shared.component.UiMessage

sealed interface AiChatUiEffect {
    data object NavigateBack : AiChatUiEffect
    data object OpenImagePicker : AiChatUiEffect
    data class ShowMessage(
        val message: UiMessage,
        val type: AppNotificationType = AppNotificationType.Info,
    ) : AiChatUiEffect
    data class NavigateToTransactionDetail(val transactionId: String) : AiChatUiEffect
    data class NavigateToBudgetDetail(val budgetId: String) : AiChatUiEffect
    data class NavigateToAddTransactionWithDraft(val draftId: String) : AiChatUiEffect
    data class OpenDraftReview(val draftId: String) : AiChatUiEffect
    data class OpenBudgetDraftReview(val draftId: String) : AiChatUiEffect
}
