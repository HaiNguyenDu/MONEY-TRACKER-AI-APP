package com.example.moneytrackerai.core.common.result

import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import retrofit2.HttpException

object ErrorMapper {

    fun fromEmptyBody(): AppError {
        return AppError.Unknown()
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
        val errorCode = serverError?.code

        return when (code) {
            400, 409, 422 -> AppError.Validation(
                message = message,
                details = details,
                code = errorCode,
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
