package com.example.moneytrackerai.core.model

data class LocationInfo(
    val id: String,
    val name: String? = null,
    val address: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
)
