package com.example.moneytrackerai.feature.ai_chat.domain.usecase

import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.feature.ai_chat.domain.model.AiChatResponse
import com.example.moneytrackerai.feature.ai_chat.domain.repository.AiChatRepository
import javax.inject.Inject

class SendAiChatUploadUseCase @Inject constructor(
    private val repository: AiChatRepository,
) {
    suspend operator fun invoke(
        uploadId: String,
        conversationId: String?,
        timezone: String,
        locale: String,
    ): AppResult<AiChatResponse> {
        return repository.sendMessage(
            message = null,
            uploadId = uploadId.trim(),
            conversationId = conversationId,
            timezone = timezone,
            locale = locale,
        )
    }
}
