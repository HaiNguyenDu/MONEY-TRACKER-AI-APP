package com.example.moneytrackerai.feature.ai_chat.domain.usecase

import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.feature.ai_chat.domain.model.AiChatResponse
import com.example.moneytrackerai.feature.ai_chat.domain.model.UpdateAiTransactionDraftOverride
import com.example.moneytrackerai.feature.ai_chat.domain.repository.AiChatRepository
import javax.inject.Inject

class UpdateAiTransactionDraftUseCase @Inject constructor(
    private val repository: AiChatRepository,
) {
    suspend operator fun invoke(
        draftId: String,
        override: UpdateAiTransactionDraftOverride,
    ): AppResult<AiChatResponse> {
        return repository.updateTransactionDraft(
            draftId = draftId.trim(),
            override = override,
        )
    }
}
