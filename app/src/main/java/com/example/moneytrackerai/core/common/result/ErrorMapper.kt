package com.example.moneytrackerai.core.common.result

import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import retrofit2.HttpException

object ErrorMapper {

    fun fromEmptyBody(): AppError {
        return AppError.Unknown("Empty response body")
    }

    fun fromThrowable(throwable: Throwable): AppError {
        return when (throwable) {
            is SocketTimeoutException -> AppError.Timeout
            is UnknownHostException,
            is ConnectException,
            is IOException -> AppError.Network
            is HttpException -> fromHttpCode(
                code = throwable.code(),
                rawErrorBody = throwable.response()?.errorBody()?.string(),
            )
            else -> AppError.Unknown(
                message = throwable.message,
                throwable = throwable,
            )
        }
    }

    fun fromHttpCode(
        code: Int,
        rawErrorBody: String? = null,
        fallbackMessage: String? = null,
    ): AppError {
        val serverError = rawErrorBody.toServerErrorDto()
        val message = serverError?.displayMessage ?: fallbackMessage
        val details = serverError?.details.orEmpty()

        return when (code) {
            400, 409, 422 -> AppError.Validation(
                message = message ?: "Please check the entered information.",
                details = details,
            )
            401 -> AppError.Unauthorized(
                message = message,
                details = details,
            )
            403 -> AppError.Forbidden(
                message = message,
                details = details,
            )
            404 -> AppError.NotFound(
                message = message,
                details = details,
            )
            in 500..599 -> AppError.Server(
                code = code,
                message = message,
                details = details,
            )
            else -> AppError.Server(
                code = code,
                message = message,
                details = details,
            )
        }
    }
}
