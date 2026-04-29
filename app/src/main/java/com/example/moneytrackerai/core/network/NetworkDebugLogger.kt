package com.example.moneytrackerai.core.network

import android.util.Log
import com.example.moneytrackerai.BuildConfig
import com.example.moneytrackerai.core.common.result.AppError

object NetworkDebugLogger {
    private const val Tag = "MoneyTrackerNetwork"
    private const val MaxLoggedBodyLength = 4_000

    fun logHttpError(
        method: String,
        url: String,
        statusCode: Int,
        appError: AppError,
        rawErrorBody: String?,
    ) {
        if (!BuildConfig.DEBUG) return

        val parsedMessage = when (appError) {
            AppError.Network -> "Network"
            AppError.Timeout -> "Timeout"
            is AppError.Forbidden -> appError.message
            is AppError.NotFound -> appError.message
            is AppError.Server -> appError.message
            is AppError.Unauthorized -> appError.message
            is AppError.Unknown -> appError.message
            is AppError.Validation -> appError.message
        }

        Log.d(
            Tag,
            buildString {
                append("HTTP error ")
                append(method)
                append(' ')
                append(url.redactSensitiveValues())
                append(" status=")
                append(statusCode)
                append(" message=")
                append(parsedMessage.orEmpty().redactSensitiveValues())

                rawErrorBody?.trim()?.takeIf { it.isNotBlank() }?.let { body ->
                    append(" raw=")
                    append(body.take(MaxLoggedBodyLength).redactSensitiveValues())
                }
            },
        )
    }

    private fun String.redactSensitiveValues(): String {
        return replace(SensitiveValueRegex) { matchResult ->
            "${matchResult.groupValues[1]}${matchResult.groupValues[2]}<redacted>"
        }
    }

    private val SensitiveValueRegex = Regex(
        pattern = "(?i)(password|access_token|accessToken|refresh_token|refreshToken|authorization|cookie)([=:]\\s*\"?)([^&\\s,}\"]+)",
    )
}
