package com.example.moneytrackerai.core.model

data class Wallet(
    val id: String,
    val name: String,
    val currencyCode: String,
    val isDefault: Boolean = false,
)
