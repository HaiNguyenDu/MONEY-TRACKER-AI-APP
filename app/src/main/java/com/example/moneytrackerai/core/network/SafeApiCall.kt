package com.example.moneytrackerai.core.network

import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.core.common.result.ErrorMapper

suspend inline fun <T> safeApiCall(
    crossinline block: suspend () -> T,
): AppResult<T> {
    return try {
        AppResult.Success(block())
    } catch (throwable: Throwable) {
        AppResult.Error(ErrorMapper.fromThrowable(throwable))
    }
}
