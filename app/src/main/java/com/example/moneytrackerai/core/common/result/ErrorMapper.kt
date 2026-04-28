package com.example.moneytrackerai.core.common.result

import java.io.IOException
import retrofit2.HttpException

object ErrorMapper {

    fun fromThrowable(throwable: Throwable): AppError {
        return when (throwable) {
            is IOException -> AppError.Network
            is HttpException -> fromHttpCode(
                code = throwable.code(),
                message = throwable.response()?.errorBody()?.string(),
            )
            else -> AppError.Unknown(throwable)
        }
    }

    fun fromHttpCode(code: Int, message: String? = null): AppError {
        return when (code) {
            401 -> AppError.Unauthorized
            403 -> AppError.Forbidden
            404 -> AppError.NotFound
            422 -> AppError.Validation(message)
            in 500..599 -> AppError.Server(code, message)
            else -> AppError.Server(code, message)
        }
    }
}
