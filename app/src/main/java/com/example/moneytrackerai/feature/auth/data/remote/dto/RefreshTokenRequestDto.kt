package com.example.moneytrackerai.feature.auth.data.remote.dto

import com.google.gson.annotations.SerializedName

data class RefreshTokenRequestDto(
    @SerializedName("refreshToken")
    val refreshToken: String,
)
