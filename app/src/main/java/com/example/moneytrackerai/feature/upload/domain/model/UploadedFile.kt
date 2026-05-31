package com.example.moneytrackerai.feature.upload.domain.model

data class UploadedFile(
    val id: String,
    val url: String?,
    val mimeType: String?,
    val purpose: String?,
)
