package com.example.moneytrackerai.feature.ai_chat.domain.model

data class UpdateAiTransactionDraftOverride(
    val walletId: String? = null,
    val categoryId: String? = null,
    val title: String? = null,
    val merchantName: String? = null,
    val amount: String? = null,
    val currencyCode: String? = null,
    val transactionDate: String? = null,
    val note: String? = null,
    val location: AiTransactionDraftLocation? = null,
    val clearLocation: Boolean = false,
)
