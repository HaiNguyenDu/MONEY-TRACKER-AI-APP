package com.example.moneytrackerai.core.network

import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.core.common.result.ErrorMapper
import kotlinx.coroutines.CancellationException
import retrofit2.Response

suspend inline fun <T> safeApiCall(
    crossinline block: suspend () -> Response<T>,
): AppResult<T> {
    return try {
        val response = block()
        if (response.isSuccessful) {
            response.body()?.let { body ->
                AppResult.Success(body)
            } ?: AppResult.Error(
                ErrorMapper.fromEmptyBody(),
            )
        } else {
            val rawErrorBody = response.errorBody()?.string()
            val appError = ErrorMapper.fromHttpCode(
                code = response.code(),
                rawErrorBody = rawErrorBody,
                fallbackMessage = response.message(),
            )
            val rawRequest = response.raw().request
            NetworkDebugLogger.logHttpError(
                method = rawRequest.method,
                url = rawRequest.url.toString(),
                statusCode = response.code(),
                appError = appError,
                rawErrorBody = rawErrorBody,
            )
            AppResult.Error(appError)
        }
    } catch (throwable: Throwable) {
        if (throwable is CancellationException) {
            throw throwable
        }
        AppResult.Error(ErrorMapper.fromThrowable(throwable))
    }
}
