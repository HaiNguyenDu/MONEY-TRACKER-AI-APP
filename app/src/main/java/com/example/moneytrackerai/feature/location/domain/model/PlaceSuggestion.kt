package com.example.moneytrackerai.feature.location.domain.model

data class PlaceSuggestion(
    val placeId: String,
    val name: String?,
    val address: String,
    val description: String,
    val provider: String,
)
