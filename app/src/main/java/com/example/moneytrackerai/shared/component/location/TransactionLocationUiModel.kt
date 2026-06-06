package com.example.moneytrackerai.shared.component.location

data class TransactionLocationUiModel(
    val id: String? = null,
    val placeId: String? = null,
    val name: String,
    val address: String,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val externalPlaceId: String? = null,
    val provider: String? = null,
    val source: TransactionLocationSourceUi = TransactionLocationSourceUi.MANUAL_SEARCH,
)

enum class TransactionLocationSourceUi {
    MANUAL_SEARCH,
    AI_TEXT_EXTRACTED,
    BILL_EXTRACTED,
    CURRENT_LOCATION,
    MANUAL_PICK,
    MERCHANT_INFERRED,
    UNKNOWN,
}

fun TransactionLocationUiModel.hasValidCoordinates(): Boolean {
    return latitude != null &&
        longitude != null &&
        latitude in -90.0..90.0 &&
        longitude in -180.0..180.0
}
