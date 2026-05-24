package com.example.moneytrackerai.feature.ai_chat.domain.model

data class ConfirmAiDraftResult(
    val message: String,
    val draftId: String,
    val transactionId: String?,
)
