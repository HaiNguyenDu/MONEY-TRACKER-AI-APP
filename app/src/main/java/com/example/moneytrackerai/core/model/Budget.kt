package com.example.moneytrackerai.core.model

data class Budget(
    val id: String,
    val name: String,
    val limit: Money,
    val categoryId: String? = null,
)
