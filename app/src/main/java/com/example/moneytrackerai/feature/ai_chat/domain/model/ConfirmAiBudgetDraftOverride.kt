package com.example.moneytrackerai.feature.ai_chat.domain.model

data class ConfirmAiBudgetDraftOverride(
    val categoryId: String? = null,
    val amount: String? = null,
    val startDate: String? = null,
    val endDate: String? = null,
    val name: String? = null,
    val periodType: String? = null,
    val currencyCode: String? = null,
)
