package com.example.moneytrackerai.feature.auth.domain.model

data class User(
    val id: String,
    val email: String?,
    val username: String?,
    val firstName: String?,
    val lastName: String?,
    val avatar: String?,
) {
    val displayName: String?
        get() = listOfNotNull(firstName, lastName)
            .joinToString(separator = " ")
            .takeIf { it.isNotBlank() }
            ?: username
            ?: email
}
