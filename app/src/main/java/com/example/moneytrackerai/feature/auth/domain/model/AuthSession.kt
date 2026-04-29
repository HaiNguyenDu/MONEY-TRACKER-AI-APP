package com.example.moneytrackerai.feature.auth.domain.model

data class AuthSession(
    val accessToken: String?,
    val refreshToken: String?,
    val user: User?,
) {
    val isAuthenticated: Boolean
        get() = !accessToken.isNullOrBlank()

    companion object {
        val Empty = AuthSession(
            accessToken = null,
            refreshToken = null,
            user = null,
        )
    }
}
