package com.example.moneytrackerai.feature.ai_chat.presentation

import android.net.Uri

sealed interface AiChatUiEvent {
    data object OnBackClick : AiChatUiEvent
    data object OnMenuClick : AiChatUiEvent
    data class OnInputChanged(val value: String) : AiChatUiEvent
    data object OnSendClick : AiChatUiEvent
    data class OnSuggestionClick(val value: String) : AiChatUiEvent
    data class OnSuggestedOptionClick(val option: AiSuggestedOptionUiModel) : AiChatUiEvent
    data object OnAttachBillClick : AiChatUiEvent
    data object OnAttachImageClick : AiChatUiEvent
    data object OnVoiceInputClick : AiChatUiEvent
    data class OnVoiceTextRecognized(val text: String) : AiChatUiEvent
    data class OnImagePicked(val uri: Uri) : AiChatUiEvent
    data class OnBillImagePicked(val uri: Uri) : AiChatUiEvent
    data class PendingBillImageReceived(val uriString: String) : AiChatUiEvent
    data class OnConfirmDraftClick(val draftId: String) : AiChatUiEvent
    data class OnRejectDraftClick(val draftId: String) : AiChatUiEvent
    data class OnEditDraftClick(val draftId: String) : AiChatUiEvent
    data class OnViewTransactionClick(val transactionId: String) : AiChatUiEvent
    data class OnConfirmBudgetDraftClick(val draftId: String) : AiChatUiEvent
    data class OnRejectBudgetDraftClick(val draftId: String) : AiChatUiEvent
    data class OnEditBudgetDraftClick(val draftId: String) : AiChatUiEvent
    data class OnViewBudgetClick(val budgetId: String) : AiChatUiEvent
    data class OnTransactionDraftEditReturned(val draftId: String) : AiChatUiEvent
    data class OnBudgetDraftEditReturned(val draftId: String) : AiChatUiEvent
    data object OnNewChatClick : AiChatUiEvent
    data object OnHistoryClick : AiChatUiEvent
    data object OnRetryRestoreHistory : AiChatUiEvent
    data object OnLoadOlderMessages : AiChatUiEvent
    data object OnOlderMessagesScrollHandled : AiChatUiEvent
    data object OnRetryClick : AiChatUiEvent
    data class OnRetryMessage(val messageId: String) : AiChatUiEvent
    data object OnDismissError : AiChatUiEvent
}
