package com.example.moneytrackerai.core.common.result

sealed interface AppError {
    data object Network : AppError
    data object Timeout : AppError
    data class Unauthorized(
        val message: String? = null,
        val details: List<String> = emptyList(),
    ) : AppError
    data class Forbidden(
        val message: String? = null,
        val details: List<String> = emptyList(),
    ) : AppError
    data class NotFound(
        val message: String? = null,
        val details: List<String> = emptyList(),
    ) : AppError
    data class Validation(
        val message: String,
        val details: List<String> = emptyList(),
    ) : AppError
    data class Server(
        val code: Int,
        val message: String? = null,
        val details: List<String> = emptyList(),
    ) : AppError
    data class Unknown(
        val message: String? = null,
        val throwable: Throwable? = null,
    ) : AppError
}

fun AppError.toUserMessage(): String {
    return when (this) {
        AppError.Network -> "Unable to connect. Please check your internet or server address."
        AppError.Timeout -> "The request timed out. Please try again."
        is AppError.Unauthorized -> message.cleanOrNull() ?: "Invalid email or password."
        is AppError.Forbidden -> "You do not have permission to perform this action."
        is AppError.NotFound -> message.cleanOrNull() ?: "Resource not found."
        is AppError.Validation -> details.toDisplayMessage(message)
        is AppError.Server -> message.cleanOrNull() ?: "Server error. Please try again."
        is AppError.Unknown -> message.cleanOrNull() ?: "Something went wrong. Please try again."
    }
}

private fun List<String>.toDisplayMessage(fallback: String): String {
    val cleanDetails = mapNotNull { it.cleanOrNull() }
    return when {
        cleanDetails.isNotEmpty() -> cleanDetails.joinToString(separator = "\n")
        else -> fallback
    }
}

private fun String?.cleanOrNull(): String? {
    return this?.trim()?.takeIf { it.isNotEmpty() }
}
