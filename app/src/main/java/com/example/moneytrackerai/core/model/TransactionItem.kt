package com.example.moneytrackerai.core.model

data class TransactionItem(
    val id: String,
    val transactionId: String,
    val name: String,
    val quantity: Double = 1.0,
    val unitPrice: Money = Money(),
    val subtotal: Money = Money(),
    val categoryId: String? = null,
)
