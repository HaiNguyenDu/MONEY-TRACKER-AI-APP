package com.example.moneytrackerai.feature.ai_chat.domain.usecase

import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.feature.ai_chat.domain.model.ConfirmAiDraftOverride
import com.example.moneytrackerai.feature.ai_chat.domain.model.ConfirmAiDraftResult
import com.example.moneytrackerai.feature.ai_chat.domain.repository.AiChatRepository
import javax.inject.Inject

class ConfirmAiTransactionDraftUseCase @Inject constructor(
    private val repository: AiChatRepository,
) {
    suspend operator fun invoke(
        draftId: String,
        override: ConfirmAiDraftOverride = ConfirmAiDraftOverride(),
    ): AppResult<ConfirmAiDraftResult> {
        return repository.confirmDraft(draftId = draftId, override = override)
    }
}
