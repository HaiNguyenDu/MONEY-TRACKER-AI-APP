package com.example.moneytrackerai.feature.ai_chat.domain.usecase

import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.feature.ai_chat.domain.model.AiConversationPage
import com.example.moneytrackerai.feature.ai_chat.domain.repository.AiChatRepository
import javax.inject.Inject

class GetOlderAiConversationMessagesUseCase @Inject constructor(
    private val repository: AiChatRepository,
) {
    suspend operator fun invoke(
        conversationId: String,
        limit: Int = 10,
        beforeCreatedAt: String,
        beforeId: String,
    ): AppResult<AiConversationPage> {
        return repository.getConversationMessages(
            conversationId = conversationId,
            limit = limit,
            beforeCreatedAt = beforeCreatedAt,
            beforeId = beforeId,
        )
    }
}
