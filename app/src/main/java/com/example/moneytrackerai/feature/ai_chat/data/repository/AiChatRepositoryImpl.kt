package com.example.moneytrackerai.feature.ai_chat.data.repository

import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.feature.ai_chat.data.mapper.toAiBillScanResponse
import com.example.moneytrackerai.feature.ai_chat.data.mapper.toAiChatResponse
import com.example.moneytrackerai.feature.ai_chat.data.mapper.toConfirmAiBudgetDraftResult
import com.example.moneytrackerai.feature.ai_chat.data.mapper.toAiConversationHistory
import com.example.moneytrackerai.feature.ai_chat.data.mapper.toAiConversationPage
import com.example.moneytrackerai.feature.ai_chat.data.mapper.toConfirmAiDraftResult
import com.example.moneytrackerai.feature.ai_chat.data.mapper.toRejectAiDraftResult
import com.example.moneytrackerai.feature.ai_chat.data.local.AiDraftStateLocalDataSource
import com.example.moneytrackerai.feature.ai_chat.data.remote.AiRemoteDataSource
import com.example.moneytrackerai.feature.ai_chat.data.remote.dto.AiBillScanRequestDto
import com.example.moneytrackerai.feature.ai_chat.data.remote.dto.AiChatRequestDto
import com.example.moneytrackerai.feature.ai_chat.data.remote.dto.ConfirmAiBudgetDraftRequestDto
import com.example.moneytrackerai.feature.ai_chat.data.remote.dto.ConfirmAiDraftRequestDto
import com.example.moneytrackerai.feature.ai_chat.data.remote.dto.UpdateAiBudgetDraftRequestDto
import com.example.moneytrackerai.feature.ai_chat.data.remote.dto.UpdateAiTransactionDraftRequestDto
import com.example.moneytrackerai.feature.ai_chat.domain.model.AiChatResponse
import com.example.moneytrackerai.feature.ai_chat.domain.model.AiConversationHistory
import com.example.moneytrackerai.feature.ai_chat.domain.model.AiConversationPage
import com.example.moneytrackerai.feature.ai_chat.domain.model.AiDraftState
import com.example.moneytrackerai.feature.ai_chat.domain.model.ConfirmAiBudgetDraftOverride
import com.example.moneytrackerai.feature.ai_chat.domain.model.ConfirmAiBudgetDraftResult
import com.example.moneytrackerai.feature.ai_chat.domain.model.ConfirmAiDraftOverride
import com.example.moneytrackerai.feature.ai_chat.domain.model.ConfirmAiDraftResult
import com.example.moneytrackerai.feature.ai_chat.domain.model.RejectAiDraftResult
import com.example.moneytrackerai.feature.ai_chat.domain.model.UpdateAiBudgetDraftOverride
import com.example.moneytrackerai.feature.ai_chat.domain.model.UpdateAiTransactionDraftOverride
import com.example.moneytrackerai.feature.ai_chat.domain.repository.AiChatRepository
import com.google.gson.JsonNull
import com.google.gson.JsonObject
import com.google.gson.JsonPrimitive
import javax.inject.Inject

class AiChatRepositoryImpl @Inject constructor(
    private val remoteDataSource: AiRemoteDataSource,
    private val draftStateLocalDataSource: AiDraftStateLocalDataSource,
) : AiChatRepository {

    override suspend fun getLatestConversation(limit: Int): AppResult<AiConversationHistory> {
        return when (val result = remoteDataSource.latestConversation(limit = limit)) {
            is AppResult.Success -> AppResult.Success(result.data.toAiConversationHistory())
            is AppResult.Error -> result
        }
    }

    override suspend fun getConversationMessages(
        conversationId: String,
        limit: Int,
        beforeCreatedAt: String,
        beforeId: String,
    ): AppResult<AiConversationPage> {
        return when (
            val result = remoteDataSource.conversationMessages(
                conversationId = conversationId,
                limit = limit,
                beforeCreatedAt = beforeCreatedAt,
                beforeId = beforeId,
            )
        ) {
            is AppResult.Success -> AppResult.Success(result.data.toAiConversationPage())
            is AppResult.Error -> result
        }
    }

    override suspend fun sendMessage(
        message: String?,
        uploadId: String?,
        conversationId: String?,
        timezone: String,
        locale: String,
    ): AppResult<AiChatResponse> {
        return when (
            val result = remoteDataSource.chat(
                AiChatRequestDto(
                    message = message?.trim()?.takeIf { it.isNotEmpty() },
                    uploadId = uploadId?.trim()?.takeIf { it.isNotEmpty() },
                    conversationId = conversationId?.trim()?.takeIf { it.isNotEmpty() },
                    timezone = timezone,
                    locale = locale,
                )
            )
        ) {
            is AppResult.Success -> AppResult.Success(result.data.toAiChatResponse())
            is AppResult.Error -> result
        }
    }

    override suspend fun scanBill(
        uploadId: String,
        walletId: String?,
        forceRescan: Boolean,
        timezone: String,
        locale: String,
    ): AppResult<AiChatResponse> {
        return when (
            val result = remoteDataSource.billScan(
                AiBillScanRequestDto(
                    uploadId = uploadId,
                    walletId = walletId?.trim()?.takeIf { it.isNotEmpty() },
                    forceRescan = forceRescan,
                    timezone = timezone,
                    locale = locale,
                )
            )
        ) {
            is AppResult.Success -> AppResult.Success(result.data.toAiBillScanResponse())
            is AppResult.Error -> result
        }
    }

    override suspend fun confirmDraft(
        draftId: String,
        override: ConfirmAiDraftOverride,
    ): AppResult<ConfirmAiDraftResult> {
        return when (
            val result = remoteDataSource.confirmDraft(
                draftId = draftId,
                request = ConfirmAiDraftRequestDto(
                    walletId = override.walletId,
                    categoryId = override.categoryId,
                    date = override.date,
                    note = override.note,
                ),
            )
        ) {
            is AppResult.Success -> AppResult.Success(result.data.toConfirmAiDraftResult())
            is AppResult.Error -> result
        }
    }

    override suspend fun rejectDraft(draftId: String): AppResult<RejectAiDraftResult> {
        return when (val result = remoteDataSource.rejectDraft(draftId)) {
            is AppResult.Success -> AppResult.Success(result.data.toRejectAiDraftResult())
            is AppResult.Error -> result
        }
    }

    override suspend fun getTransactionDraft(draftId: String): AppResult<AiChatResponse> {
        return when (val result = remoteDataSource.transactionDraft(draftId)) {
            is AppResult.Success -> AppResult.Success(result.data.toAiChatResponse())
            is AppResult.Error -> result
        }
    }

    override suspend fun updateTransactionDraft(
        draftId: String,
        override: UpdateAiTransactionDraftOverride,
    ): AppResult<AiChatResponse> {
        return when (
            val result = remoteDataSource.updateDraft(
                draftId = draftId,
                request = UpdateAiTransactionDraftRequestDto(
                    walletId = override.walletId,
                    categoryId = override.categoryId,
                    title = override.title?.trim()?.takeIf { it.isNotEmpty() },
                    merchantName = override.merchantName?.trim()?.takeIf { it.isNotEmpty() },
                    amount = override.amount?.trim()?.takeIf { it.isNotEmpty() },
                    currencyCode = override.currencyCode?.trim()?.takeIf { it.isNotEmpty() },
                    transactionDate = override.transactionDate?.trim()?.takeIf { it.isNotEmpty() },
                    note = override.note,
                    location = when {
                        override.clearLocation -> JsonNull.INSTANCE
                        override.location != null -> override.location.toRequestJson()
                        else -> null
                    },
                ),
            )
        ) {
            is AppResult.Success -> AppResult.Success(result.data.toAiChatResponse())
            is AppResult.Error -> result
        }
    }

    override suspend fun confirmBudgetDraft(
        draftId: String,
        override: ConfirmAiBudgetDraftOverride,
    ): AppResult<ConfirmAiBudgetDraftResult> {
        return when (
            val result = remoteDataSource.confirmBudgetDraft(
                draftId = draftId,
                request = ConfirmAiBudgetDraftRequestDto(
                    categoryId = override.categoryId,
                    amount = override.amount,
                    startDate = override.startDate,
                    endDate = override.endDate,
                    name = override.name,
                    periodType = override.periodType,
                    currencyCode = override.currencyCode,
                ),
            )
        ) {
            is AppResult.Success -> AppResult.Success(result.data.toConfirmAiBudgetDraftResult())
            is AppResult.Error -> result
        }
    }

    override suspend fun rejectBudgetDraft(draftId: String): AppResult<RejectAiDraftResult> {
        return when (val result = remoteDataSource.rejectBudgetDraft(draftId)) {
            is AppResult.Success -> AppResult.Success(result.data.toRejectAiDraftResult())
            is AppResult.Error -> result
        }
    }

    override suspend fun getBudgetDraft(draftId: String): AppResult<AiChatResponse> {
        return when (val result = remoteDataSource.budgetDraft(draftId)) {
            is AppResult.Success -> AppResult.Success(result.data.toAiChatResponse())
            is AppResult.Error -> result
        }
    }

    override suspend fun updateBudgetDraft(
        draftId: String,
        override: UpdateAiBudgetDraftOverride,
    ): AppResult<AiChatResponse> {
        return when (
            val result = remoteDataSource.updateBudgetDraft(
                draftId = draftId,
                request = UpdateAiBudgetDraftRequestDto(
                    name = override.name?.trim()?.takeIf { it.isNotEmpty() },
                    amount = override.amount?.trim()?.takeIf { it.isNotEmpty() },
                    currencyCode = override.currencyCode?.trim()?.takeIf { it.isNotEmpty() },
                    startDate = override.startDate?.trim()?.takeIf { it.isNotEmpty() },
                    endDate = override.endDate?.trim()?.takeIf { it.isNotEmpty() },
                    categoryId = override.categoryId
                        ?.trim()
                        ?.takeIf { it.isNotEmpty() }
                        ?.let(::JsonPrimitive)
                        ?: JsonNull.INSTANCE,
                ),
            )
        ) {
            is AppResult.Success -> AppResult.Success(result.data.toAiChatResponse())
            is AppResult.Error -> result
        }
    }

    override suspend fun getLocalDraftStates(): Map<String, AiDraftState> {
        return draftStateLocalDataSource.getDraftStates()
    }

    override suspend fun saveLocalDraftState(state: AiDraftState) {
        draftStateLocalDataSource.saveDraftState(state)
    }
}

private fun com.example.moneytrackerai.feature.ai_chat.domain.model.AiTransactionDraftLocation.toRequestJson(): JsonObject {
    return JsonObject().apply {
        placeName?.trim()?.takeIf { it.isNotEmpty() }?.let { addProperty("placeName", it) }
        address?.trim()?.takeIf { it.isNotEmpty() }?.let { addProperty("address", it) }
        latitude?.let { addProperty("latitude", it) }
        longitude?.let { addProperty("longitude", it) }
        externalPlaceId?.trim()?.takeIf { it.isNotEmpty() }?.let { addProperty("externalPlaceId", it) }
        provider?.trim()?.takeIf { it.isNotEmpty() }?.let { addProperty("provider", it) }
        addProperty("source", source.toBackendLocationSource())
    }
}

private fun String?.toBackendLocationSource(): String {
    return when (this?.trim()) {
        "MANUAL_SEARCH",
        "AI_TEXT_EXTRACTED",
        "BILL_EXTRACTED",
        "CURRENT_LOCATION",
        "MANUAL_PICK",
        "MERCHANT_INFERRED" -> this.trim()
        else -> "MANUAL_SEARCH"
    }
}
