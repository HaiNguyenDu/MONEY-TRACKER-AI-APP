package com.example.moneytrackerai.feature.ai_chat.domain.usecase

import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.feature.ai_chat.domain.model.AiConversationHistory
import com.example.moneytrackerai.feature.ai_chat.domain.repository.AiChatRepository
import javax.inject.Inject

class GetLatestAiConversationUseCase @Inject constructor(
    private val repository: AiChatRepository,
) {
    suspend operator fun invoke(limit: Int = 10): AppResult<AiConversationHistory> {
        return repository.getLatestConversation(limit = limit)
    }
}
