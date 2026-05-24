package com.example.moneytrackerai.feature.ai_chat.domain.model

data class AiBudgetDraft(
    val id: String,
    val name: String,
    val amount: String,
    val spentAmount: String,
    val remainingAmount: String?,
    val progressPercent: Double,
    val currencyCode: String,
    val categoryId: String?,
    val categoryName: String?,
    val periodType: String?,
    val startDate: String?,
    val endDate: String?,
    val displayPeriod: String,
    val confidence: Double?,
    val needsReview: Boolean,
    val warnings: List<String>,
    val status: AiDraftStatus,
    val canConfirm: Boolean,
    val canReject: Boolean,
    val budgetId: String?,
)
