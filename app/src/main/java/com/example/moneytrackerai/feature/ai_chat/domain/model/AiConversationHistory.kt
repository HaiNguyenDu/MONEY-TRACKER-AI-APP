package com.example.moneytrackerai.feature.ai_chat.domain.model

import com.google.gson.JsonElement

data class AiConversationHistory(
    val conversation: AiConversation?,
    val messages: List<AiConversationMessage>,
    val hasMoreBefore: Boolean = false,
    val oldestCursor: AiMessageCursor? = null,
)

data class AiConversationPage(
    val messages: List<AiConversationMessage>,
    val hasMoreBefore: Boolean,
    val oldestCursor: AiMessageCursor?,
)

data class AiMessageCursor(
    val createdAt: String,
    val id: String,
)

data class AiConversation(
    val id: String,
    val title: String?,
    val intent: AiIntent,
    val type: String?,
    val createdAt: String?,
    val updatedAt: String?,
)

data class AiConversationMessage(
    val id: String,
    val role: AiConversationMessageRole,
    val content: String,
    val imageUrls: List<String>,
    val uploadId: String?,
    val intent: AiIntent,
    val draftId: String?,
    val draftTransaction: AiTransactionDraft?,
    val draftBudget: AiBudgetDraft?,
    val data: JsonElement?,
    val suggestedOptions: List<AiSuggestedOption>,
    val reportCards: List<AiReportCard>,
    val requiresConfirmation: Boolean,
    val status: AiDraftStatus,
    val draftState: AiDraftState?,
    val confidence: Double?,
    val warnings: List<String>,
    val source: String?,
    val createdAt: String?,
)

enum class AiConversationMessageRole {
    User,
    Assistant,
}
