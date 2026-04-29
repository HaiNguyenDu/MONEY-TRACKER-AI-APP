package com.example.moneytrackerai.core.datastore

data class SessionData(
    val accessToken: String? = null,
    val refreshToken: String? = null,
    val userId: String? = null,
    val email: String? = null,
    val username: String? = null,
    val firstName: String? = null,
    val lastName: String? = null,
    val avatar: String? = null,
)
