package com.example.moneytrackerai.feature.ai_chat.domain.usecase

import com.example.moneytrackerai.feature.ai_chat.domain.model.AiDraftState
import com.example.moneytrackerai.feature.ai_chat.domain.repository.AiChatRepository
import javax.inject.Inject

class GetLocalAiDraftStatesUseCase @Inject constructor(
    private val repository: AiChatRepository,
) {
    suspend operator fun invoke(): Map<String, AiDraftState> {
        return repository.getLocalDraftStates()
    }
}
