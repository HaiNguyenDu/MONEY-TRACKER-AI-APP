package com.example.moneytrackerai.feature.ai_chat.domain.usecase

import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.feature.ai_chat.domain.model.AiChatResponse
import com.example.moneytrackerai.feature.ai_chat.domain.repository.AiChatRepository
import javax.inject.Inject

class ScanBillWithAiUseCase @Inject constructor(
    private val repository: AiChatRepository,
) {
    suspend operator fun invoke(
        uploadId: String,
        walletId: String?,
        forceRescan: Boolean,
        timezone: String,
        locale: String,
    ): AppResult<AiChatResponse> {
        return repository.scanBill(
            uploadId = uploadId,
            walletId = walletId,
            forceRescan = forceRescan,
            timezone = timezone,
            locale = locale,
        )
    }
}
