package com.example.moneytrackerai.core.model

data class Transaction(
    val id: String,
    val walletId: String,
    val categoryId: String,
    val amount: Money,
    val note: String? = null,
    val occurredAtEpochMillis: Long? = null,
)
