package com.example.moneytrackerai.feature.ai_chat.domain.model

enum class AiDraftStatus {
    Pending,
    Confirmed,
    Rejected,
    Expired,
    Failed,
    Unknown,
}

data class AiDraftState(
    val draftId: String,
    val status: AiDraftStatus,
    val transactionId: String?,
    val budgetId: String? = null,
    val confirmedAt: String?,
    val rejectedAt: String?,
    val updatedAt: String?,
    val canConfirm: Boolean,
    val canReject: Boolean,
)
