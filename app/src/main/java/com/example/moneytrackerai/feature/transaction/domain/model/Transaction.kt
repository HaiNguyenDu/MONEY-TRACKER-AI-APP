package com.example.moneytrackerai.feature.transaction.domain.model

import java.math.BigDecimal

data class Transaction(
    val id: String,
    val title: String,
    val note: String?,
    val amount: BigDecimal,
    val currencyCode: String,
    val type: TransactionType,
    val categoryId: String?,
    val categoryName: String?,
    val categoryIcon: String?,
    val walletId: String?,
    val walletName: String?,
    val walletType: String?,
    val occurredAt: String?,
    val hasLocation: Boolean,
    val hasAttachment: Boolean,
    val isExcludedFromReport: Boolean,
    val isAiDetection: Boolean,
)
