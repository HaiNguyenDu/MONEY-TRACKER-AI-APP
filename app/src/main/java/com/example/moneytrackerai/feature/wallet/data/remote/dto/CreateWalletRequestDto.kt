package com.example.moneytrackerai.feature.wallet.data.remote.dto

import com.google.gson.annotations.SerializedName
import java.math.BigDecimal

data class CreateWalletRequestDto(
    @SerializedName("name")
    val name: String,
    @SerializedName("type")
    val type: String,
    @SerializedName("icon")
    val icon: String,
    @SerializedName("description")
    val description: String?,
    @SerializedName("balance")
    val balance: BigDecimal,
    @SerializedName("currencyCode")
    val currencyCode: String,
    @SerializedName("color")
    val color: String,
    @SerializedName("isDefault")
    val isDefault: Boolean,
    @SerializedName("isExcludedFromReport")
    val isExcludedFromReport: Boolean,
)
