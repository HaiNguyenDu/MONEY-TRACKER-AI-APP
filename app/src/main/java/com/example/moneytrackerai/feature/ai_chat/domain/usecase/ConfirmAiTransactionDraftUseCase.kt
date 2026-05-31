package com.example.moneytrackerai.feature.ai_chat.domain.usecase

import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.core.event.AppDataChangeBus
import com.example.moneytrackerai.core.event.emitTransactionMutation
import com.example.moneytrackerai.feature.ai_chat.domain.model.ConfirmAiDraftOverride
import com.example.moneytrackerai.feature.ai_chat.domain.model.ConfirmAiDraftResult
import com.example.moneytrackerai.feature.ai_chat.domain.repository.AiChatRepository
import javax.inject.Inject

class ConfirmAiTransactionDraftUseCase @Inject constructor(
    private val repository: AiChatRepository,
    private val appDataChangeBus: AppDataChangeBus,
) {
    suspend operator fun invoke(
        draftId: String,
        override: ConfirmAiDraftOverride = ConfirmAiDraftOverride(),
    ): AppResult<ConfirmAiDraftResult> {
        val result = repository.confirmDraft(draftId = draftId, override = override)
        if (result is AppResult.Success) {
            appDataChangeBus.emitTransactionMutation(
                transactionId = result.data.transactionId,
                walletId = override.walletId,
            )
        }
        return result
    }
}
