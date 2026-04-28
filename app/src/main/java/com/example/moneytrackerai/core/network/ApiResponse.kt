package com.example.moneytrackerai.core.network

data class ApiResponse<T>(
    val data: T? = null,
    val message: String? = null,
    val success: Boolean = true,
)
