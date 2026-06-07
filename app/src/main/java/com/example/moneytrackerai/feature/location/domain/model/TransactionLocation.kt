package com.example.moneytrackerai.feature.location.domain.model

data class TransactionLocation(
    val latitude: Double,
    val longitude: Double,
    val placeName: String?,
    val address: String?,
    val externalPlaceId: String?,
    val provider: String?,
    val source: TransactionLocationSource,
)

enum class TransactionLocationSource {
    MANUAL_SEARCH,
    AI_TEXT_EXTRACTED,
    BILL_EXTRACTED,
    CURRENT_LOCATION,
    MANUAL_PICK,
    MERCHANT_INFERRED,
    UNKNOWN,
}
