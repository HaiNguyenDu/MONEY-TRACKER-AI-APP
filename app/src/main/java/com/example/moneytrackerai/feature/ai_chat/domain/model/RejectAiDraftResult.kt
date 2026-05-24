package com.example.moneytrackerai.feature.ai_chat.domain.model

data class RejectAiDraftResult(
    val success: Boolean,
    val draftId: String,
    val status: String,
)
