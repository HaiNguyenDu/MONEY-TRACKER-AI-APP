package com.example.moneytrackerai.feature.transaction.domain.model

data class TransactionPage(
    val items: List<Transaction>,
    val page: Int,
    val limit: Int,
    val total: Int,
    val totalPages: Int,
    val hasNextPage: Boolean,
)
