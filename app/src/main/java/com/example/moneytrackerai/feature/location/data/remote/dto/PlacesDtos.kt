package com.example.moneytrackerai.feature.location.data.remote.dto

data class PlaceSuggestionDto(
    val placeId: String?,
    val id: String?,
    val name: String?,
    val placeName: String?,
    val address: String?,
    val description: String?,
    val provider: String?,
)

data class ResolvedPlaceDto(
    val placeId: String?,
    val externalPlaceId: String?,
    val name: String?,
    val placeName: String?,
    val address: String?,
    val latitude: Double?,
    val longitude: Double?,
    val lat: Double?,
    val lng: Double?,
    val provider: String?,
)
