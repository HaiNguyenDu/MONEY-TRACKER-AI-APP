package com.example.moneytrackerai.feature.ai_chat.domain.model

data class UpdateAiBudgetDraftOverride(
    val name: String? = null,
    val amount: String? = null,
    val currencyCode: String? = null,
    val startDate: String? = null,
    val endDate: String? = null,
    val categoryId: String? = null,
)
