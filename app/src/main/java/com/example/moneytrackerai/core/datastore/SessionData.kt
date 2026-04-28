package com.example.moneytrackerai.core.datastore

data class SessionData(
    val accessToken: String? = null,
    val refreshToken: String? = null,
    val userId: String? = null,
)
