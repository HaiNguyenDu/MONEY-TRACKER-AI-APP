package com.example.moneytrackerai.feature.ai_chat.domain.usecase

import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.feature.ai_chat.domain.model.AiChatResponse
import com.example.moneytrackerai.feature.ai_chat.domain.repository.AiChatRepository
import javax.inject.Inject

class SendAiChatMessageUseCase @Inject constructor(
    private val repository: AiChatRepository,
) {
    suspend operator fun invoke(
        message: String,
        conversationId: String?,
        timezone: String,
        locale: String,
    ): AppResult<AiChatResponse> {
        return repository.sendMessage(
            message = message.trim(),
            uploadId = null,
            conversationId = conversationId,
            timezone = timezone,
            locale = locale,
        )
    }
}
