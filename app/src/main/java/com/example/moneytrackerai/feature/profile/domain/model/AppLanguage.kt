package com.example.moneytrackerai.feature.profile.domain.model

enum class AppLanguage(
    val languageTag: String,
) {
    English("en"),
    Vietnamese("vi");

    companion object {
        fun fromTag(tag: String?): AppLanguage {
            return when (tag?.trim()?.lowercase()) {
                Vietnamese.languageTag -> Vietnamese
                else -> English
            }
        }
    }
}
