package com.example.moneytrackerai.feature.ai_chat.domain.usecase

import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.feature.ai_chat.domain.model.ConfirmAiBudgetDraftOverride
import com.example.moneytrackerai.feature.ai_chat.domain.model.ConfirmAiBudgetDraftResult
import com.example.moneytrackerai.feature.ai_chat.domain.repository.AiChatRepository
import javax.inject.Inject

class ConfirmAiBudgetDraftUseCase @Inject constructor(
    private val repository: AiChatRepository,
) {
    suspend operator fun invoke(
        draftId: String,
        override: ConfirmAiBudgetDraftOverride = ConfirmAiBudgetDraftOverride(),
    ): AppResult<ConfirmAiBudgetDraftResult> {
        return repository.confirmBudgetDraft(draftId = draftId, override = override)
    }
}
