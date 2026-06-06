package com.example.moneytrackerai.feature.ai_chat.data.remote

import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.core.network.safeApiCall
import com.example.moneytrackerai.feature.ai_chat.data.remote.dto.AiBillScanRequestDto
import com.example.moneytrackerai.feature.ai_chat.data.remote.dto.AiChatRequestDto
import com.example.moneytrackerai.feature.ai_chat.data.remote.dto.ConfirmAiBudgetDraftRequestDto
import com.example.moneytrackerai.feature.ai_chat.data.remote.dto.ConfirmAiDraftRequestDto
import com.example.moneytrackerai.feature.ai_chat.data.remote.dto.UpdateAiBudgetDraftRequestDto
import com.example.moneytrackerai.feature.ai_chat.data.remote.dto.UpdateAiTransactionDraftRequestDto
import com.google.gson.JsonElement
import javax.inject.Inject

class AiRemoteDataSource @Inject constructor(
    private val api: AiApi,
) {
    suspend fun latestConversation(limit: Int): AppResult<JsonElement> {
        return safeApiCall { api.latestConversation(limit = limit) }
    }

    suspend fun conversationMessages(
        conversationId: String,
        limit: Int,
        beforeCreatedAt: String,
        beforeId: String,
    ): AppResult<JsonElement> {
        return safeApiCall {
            api.conversationMessages(
                conversationId = conversationId,
                limit = limit,
                beforeCreatedAt = beforeCreatedAt,
                beforeId = beforeId,
            )
        }
    }

    suspend fun chat(request: AiChatRequestDto): AppResult<JsonElement> {
        return safeApiCall { api.chat(request) }
    }

    suspend fun billScan(request: AiBillScanRequestDto): AppResult<JsonElement> {
        return safeApiCall { api.billScan(request) }
    }

    suspend fun confirmDraft(
        draftId: String,
        request: ConfirmAiDraftRequestDto,
    ): AppResult<JsonElement> {
        return safeApiCall { api.confirmDraft(draftId = draftId, request = request) }
    }

    suspend fun rejectDraft(draftId: String): AppResult<JsonElement> {
        return safeApiCall { api.rejectDraft(draftId) }
    }

    suspend fun transactionDraft(draftId: String): AppResult<JsonElement> {
        return safeApiCall { api.getTransactionDraft(draftId) }
    }

    suspend fun updateDraft(
        draftId: String,
        request: UpdateAiTransactionDraftRequestDto,
    ): AppResult<JsonElement> {
        return safeApiCall { api.updateDraft(draftId = draftId, request = request) }
    }

    suspend fun confirmBudgetDraft(
        draftId: String,
        request: ConfirmAiBudgetDraftRequestDto,
    ): AppResult<JsonElement> {
        return safeApiCall { api.confirmBudgetDraft(draftId = draftId, request = request) }
    }

    suspend fun rejectBudgetDraft(draftId: String): AppResult<JsonElement> {
        return safeApiCall { api.rejectBudgetDraft(draftId) }
    }

    suspend fun budgetDraft(draftId: String): AppResult<JsonElement> {
        return safeApiCall { api.getBudgetDraft(draftId) }
    }

    suspend fun updateBudgetDraft(
        draftId: String,
        request: UpdateAiBudgetDraftRequestDto,
    ): AppResult<JsonElement> {
        return safeApiCall { api.updateBudgetDraft(draftId = draftId, request = request) }
    }
}
