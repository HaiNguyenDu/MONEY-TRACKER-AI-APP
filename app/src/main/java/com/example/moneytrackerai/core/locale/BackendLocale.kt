package com.example.moneytrackerai.core.locale

object BackendLocale {
    const val Default: String = "vi-VN"

    fun fromLanguageCode(languageCode: String?): String {
        return when (languageCode?.trim()?.lowercase()) {
            "vi", "vi-vn" -> "vi-VN"
            "en", "en-us" -> "en-US"
            else -> Default
        }
    }
}
