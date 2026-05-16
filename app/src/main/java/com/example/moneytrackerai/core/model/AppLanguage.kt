package com.example.moneytrackerai.core.model

enum class AppLanguage(
    val code: String,
    val displayName: String,
    val nativeName: String,
) {
    English("en", "English", "English"),
    Vietnamese("vi", "Vietnamese", "Tiếng Việt");

    val languageTag: String
        get() = code

    companion object {
        fun fromCode(code: String?): AppLanguage {
            return entries.firstOrNull { it.code == code?.trim()?.lowercase() } ?: English
        }

        fun fromTag(tag: String?): AppLanguage = fromCode(tag)
    }
}
