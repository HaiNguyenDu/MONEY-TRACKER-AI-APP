package com.example.moneytrackerai.feature.transaction.data.remote.dto

data class TransactionResponseDto(
    val id: String?,
    val title: String?,
    val note: String?,
    val amount: String?,
    val currencyCode: String?,
    val type: String?,
    val categoryId: String?,
    val categoryName: String?,
    val categoryIcon: String?,
    val walletId: String?,
    val walletName: String?,
    val walletType: String?,
    val occurredAt: String?,
    val hasLocation: Boolean?,
    val hasAttachment: Boolean?,
    val isExcludedFromReport: Boolean?,
    val isAiDetection: Boolean?,
)
