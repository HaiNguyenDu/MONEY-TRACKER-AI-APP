package com.example.moneytrackerai.feature.ai_chat.domain.model

data class ConfirmAiBudgetDraftResult(
    val message: String,
    val draftId: String,
    val budgetId: String?,
)
