package com.example.moneytrackerai.feature.ai_chat.domain.model

data class AiReportCard(
    val id: String,
    val title: String,
    val value: String?,
    val subtitle: String?,
    val trend: String?,
)
