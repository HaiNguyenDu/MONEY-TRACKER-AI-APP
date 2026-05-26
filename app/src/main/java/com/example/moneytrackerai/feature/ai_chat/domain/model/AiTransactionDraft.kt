package com.example.moneytrackerai.feature.ai_chat.domain.model

data class AiTransactionDraft(
    val title: String?,
    val type: String,
    val amount: String,
    val currencyCode: String,
    val date: String?,
    val walletId: String?,
    val walletName: String?,
    val categoryId: String?,
    val categoryName: String?,
    val categoryDisplayName: String?,
    val note: String?,
    val imageUrls: List<String>,
    val uploadIds: List<String>,
    val items: List<AiTransactionDraftItem>,
    val isAiDetection: Boolean,
    val needsReview: Boolean,
    val placeName: String?,
    val address: String?,
    val latitude: Double?,
    val longitude: Double?,
)
