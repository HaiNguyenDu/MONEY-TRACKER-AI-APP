package com.example.moneytrackerai.core.network

import android.util.Log
import okhttp3.logging.HttpLoggingInterceptor

class SafeHttpLogger : HttpLoggingInterceptor.Logger {
    override fun log(message: String) {
        Log.d(Tag, message.redactSensitiveValues())
    }

    private fun String.redactSensitiveValues(): String {
        return this
//        replace(SensitiveValueRegex) { matchResult ->
//            "${matchResult.groupValues[1]}${matchResult.groupValues[2]}<redacted>"
//        }
    }

    private companion object {
        const val Tag = "MoneyTrackerHttp"

        val SensitiveValueRegex = Regex(
            pattern = "(?i)(password|access_token|accessToken|refresh_token|refreshToken|token|authorization|cookie|set-cookie)([=:]\\s*\"?)([^&\\s,}\"]+)",
        )
    }
}
