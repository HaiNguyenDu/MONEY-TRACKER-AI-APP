package com.example.moneytrackerai.feature.ai_chat.domain.model

data class AiSuggestedOption(
    val id: String,
    val name: String,
    val type: String?,
    val kind: String?,
)
