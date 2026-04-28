package com.example.moneytrackerai.core.model

data class Money(
    val minorUnits: Long = 0L,
    val currencyCode: String = "USD",
)
