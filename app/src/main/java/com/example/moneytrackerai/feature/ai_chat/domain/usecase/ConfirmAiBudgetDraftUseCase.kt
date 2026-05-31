package com.example.moneytrackerai.feature.ai_chat.domain.usecase

import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.core.event.AppDataChangeBus
import com.example.moneytrackerai.core.event.emitBudgetMutation
import com.example.moneytrackerai.feature.ai_chat.domain.model.ConfirmAiBudgetDraftOverride
import com.example.moneytrackerai.feature.ai_chat.domain.model.ConfirmAiBudgetDraftResult
import com.example.moneytrackerai.feature.ai_chat.domain.repository.AiChatRepository
import javax.inject.Inject

class ConfirmAiBudgetDraftUseCase @Inject constructor(
    private val repository: AiChatRepository,
    private val appDataChangeBus: AppDataChangeBus,
) {
    suspend operator fun invoke(
        draftId: String,
        override: ConfirmAiBudgetDraftOverride = ConfirmAiBudgetDraftOverride(),
    ): AppResult<ConfirmAiBudgetDraftResult> {
        val result = repository.confirmBudgetDraft(draftId = draftId, override = override)
        if (result is AppResult.Success) {
            appDataChangeBus.emitBudgetMutation(result.data.budgetId)
        }
        return result
    }
}
