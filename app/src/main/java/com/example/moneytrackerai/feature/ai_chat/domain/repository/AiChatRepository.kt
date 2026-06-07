package com.example.moneytrackerai.feature.ai_chat.domain.repository

import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.feature.ai_chat.domain.model.AiConversationHistory
import com.example.moneytrackerai.feature.ai_chat.domain.model.AiChatResponse
import com.example.moneytrackerai.feature.ai_chat.domain.model.AiConversationPage
import com.example.moneytrackerai.feature.ai_chat.domain.model.AiDraftState
import com.example.moneytrackerai.feature.ai_chat.domain.model.ConfirmAiBudgetDraftOverride
import com.example.moneytrackerai.feature.ai_chat.domain.model.ConfirmAiBudgetDraftResult
import com.example.moneytrackerai.feature.ai_chat.domain.model.ConfirmAiDraftOverride
import com.example.moneytrackerai.feature.ai_chat.domain.model.ConfirmAiDraftResult
import com.example.moneytrackerai.feature.ai_chat.domain.model.RejectAiDraftResult
import com.example.moneytrackerai.feature.ai_chat.domain.model.UpdateAiBudgetDraftOverride
import com.example.moneytrackerai.feature.ai_chat.domain.model.UpdateAiTransactionDraftOverride

interface AiChatRepository {
    suspend fun getLatestConversation(limit: Int): AppResult<AiConversationHistory>

    suspend fun getConversationMessages(
        conversationId: String,
        limit: Int,
        beforeCreatedAt: String,
        beforeId: String,
    ): AppResult<AiConversationPage>

    suspend fun sendMessage(
        message: String?,
        uploadId: String?,
        conversationId: String?,
        timezone: String,
        locale: String,
    ): AppResult<AiChatResponse>

    suspend fun scanBill(
        uploadId: String,
        walletId: String?,
        forceRescan: Boolean,
        timezone: String,
        locale: String,
    ): AppResult<AiChatResponse>

    suspend fun confirmDraft(
        draftId: String,
        override: ConfirmAiDraftOverride,
    ): AppResult<ConfirmAiDraftResult>

    suspend fun rejectDraft(draftId: String): AppResult<RejectAiDraftResult>

    suspend fun getTransactionDraft(draftId: String): AppResult<AiChatResponse>

    suspend fun updateTransactionDraft(
        draftId: String,
        override: UpdateAiTransactionDraftOverride,
    ): AppResult<AiChatResponse>

    suspend fun confirmBudgetDraft(
        draftId: String,
        override: ConfirmAiBudgetDraftOverride,
    ): AppResult<ConfirmAiBudgetDraftResult>

    suspend fun rejectBudgetDraft(draftId: String): AppResult<RejectAiDraftResult>

    suspend fun getBudgetDraft(draftId: String): AppResult<AiChatResponse>

    suspend fun updateBudgetDraft(
        draftId: String,
        override: UpdateAiBudgetDraftOverride,
    ): AppResult<AiChatResponse>

    suspend fun getLocalDraftStates(): Map<String, AiDraftState>

    suspend fun saveLocalDraftState(state: AiDraftState)
}
