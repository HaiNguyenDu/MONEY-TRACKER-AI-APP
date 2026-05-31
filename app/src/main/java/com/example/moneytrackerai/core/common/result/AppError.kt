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
        val message: String? = null,
        val details: List<String> = emptyList(),
        val code: String? = null,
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
