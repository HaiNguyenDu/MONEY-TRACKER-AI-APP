package com.example.moneytrackerai.feature.ai_chat.data.remote

import com.example.moneytrackerai.feature.ai_chat.data.remote.dto.AiBillScanRequestDto
import com.example.moneytrackerai.feature.ai_chat.data.remote.dto.AiChatRequestDto
import com.example.moneytrackerai.feature.ai_chat.data.remote.dto.ConfirmAiBudgetDraftRequestDto
import com.example.moneytrackerai.feature.ai_chat.data.remote.dto.ConfirmAiDraftRequestDto
import com.example.moneytrackerai.feature.ai_chat.data.remote.dto.UpdateAiBudgetDraftRequestDto
import com.example.moneytrackerai.feature.ai_chat.data.remote.dto.UpdateAiTransactionDraftRequestDto
import com.google.gson.JsonElement
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Body
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface AiApi {
    @GET("ai/conversations/latest")
    suspend fun latestConversation(
        @Query("limit") limit: Int = 10,
    ): Response<JsonElement>

    @GET("ai/conversations/{id}/messages")
    suspend fun conversationMessages(
        @Path("id") conversationId: String,
        @Query("limit") limit: Int = 10,
        @Query("beforeCreatedAt") beforeCreatedAt: String? = null,
        @Query("beforeId") beforeId: String? = null,
    ): Response<JsonElement>

    @POST("ai/chat")
    suspend fun chat(@Body request: AiChatRequestDto): Response<JsonElement>

    @POST("ai/bill-scan")
    suspend fun billScan(@Body request: AiBillScanRequestDto): Response<JsonElement>

    @POST("ai/transaction-drafts/{id}/confirm")
    suspend fun confirmDraft(
        @Path("id") draftId: String,
        @Body request: ConfirmAiDraftRequestDto,
    ): Response<JsonElement>

    @POST("ai/transaction-drafts/{id}/reject")
    suspend fun rejectDraft(@Path("id") draftId: String): Response<JsonElement>

    @GET("ai/transaction-drafts/{id}")
    suspend fun getTransactionDraft(@Path("id") draftId: String): Response<JsonElement>

    @PATCH("ai/transaction-drafts/{id}")
    suspend fun updateDraft(
        @Path("id") draftId: String,
        @Body request: UpdateAiTransactionDraftRequestDto,
    ): Response<JsonElement>

    @POST("ai/budget-drafts/{id}/confirm")
    suspend fun confirmBudgetDraft(
        @Path("id") draftId: String,
        @Body request: ConfirmAiBudgetDraftRequestDto,
    ): Response<JsonElement>

    @POST("ai/budget-drafts/{id}/reject")
    suspend fun rejectBudgetDraft(@Path("id") draftId: String): Response<JsonElement>

    @GET("ai/budget-drafts/{id}")
    suspend fun getBudgetDraft(@Path("id") draftId: String): Response<JsonElement>

    @PATCH("ai/budget-drafts/{id}")
    suspend fun updateBudgetDraft(
        @Path("id") draftId: String,
        @Body request: UpdateAiBudgetDraftRequestDto,
    ): Response<JsonElement>
}
