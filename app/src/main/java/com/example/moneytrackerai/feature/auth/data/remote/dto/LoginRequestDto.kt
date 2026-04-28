package com.example.moneytrackerai.feature.auth.data.remote.dto

import com.google.gson.annotations.SerializedName

data class LoginRequestDto(
    @SerializedName("identifier")
    val identifier: String,
    @SerializedName("password")
    val password: String,
    @SerializedName("deviceId")
    val deviceId: String,
)
