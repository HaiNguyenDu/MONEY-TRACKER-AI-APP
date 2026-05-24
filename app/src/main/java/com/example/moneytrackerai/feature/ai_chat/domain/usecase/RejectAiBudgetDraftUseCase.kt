package com.example.moneytrackerai.feature.ai_chat.domain.usecase

import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.feature.ai_chat.domain.model.RejectAiDraftResult
import com.example.moneytrackerai.feature.ai_chat.domain.repository.AiChatRepository
import javax.inject.Inject

class RejectAiBudgetDraftUseCase @Inject constructor(
    private val repository: AiChatRepository,
) {
    suspend operator fun invoke(draftId: String): AppResult<RejectAiDraftResult> {
        return repository.rejectBudgetDraft(draftId)
    }
}
