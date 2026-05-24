package com.example.moneytrackerai.feature.ai_chat.domain.model

import com.google.gson.JsonElement

data class AiChatResponse(
    val conversationId: String?,
    val messageId: String?,
    val intent: AiIntent,
    val message: String,
    val data: JsonElement?,
    val draftId: String?,
    val draftTransaction: AiTransactionDraft?,
    val draftBudgetId: String?,
    val draftBudget: AiBudgetDraft?,
    val suggestedOptions: List<AiSuggestedOption>,
    val reportCards: List<AiReportCard>,
    val requiresConfirmation: Boolean,
    val status: AiDraftStatus,
    val draftState: AiDraftState?,
    val confidence: Double?,
    val warnings: List<String>,
    val source: String?,
    val durationMs: Long?,
)
