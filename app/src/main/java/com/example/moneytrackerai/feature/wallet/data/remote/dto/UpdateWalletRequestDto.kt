package com.example.moneytrackerai.feature.wallet.data.remote.dto

import com.google.gson.annotations.SerializedName
import java.math.BigDecimal

data class UpdateWalletRequestDto(
    @SerializedName("name")
    val name: String? = null,
    @SerializedName("type")
    val type: String? = null,
    @SerializedName("icon")
    val icon: String? = null,
    @SerializedName("description")
    val description: String? = null,
    @SerializedName("balance")
    val balance: BigDecimal? = null,
    @SerializedName("currencyCode")
    val currencyCode: String? = null,
    @SerializedName("color")
    val color: String? = null,
    @SerializedName("isDefault")
    val isDefault: Boolean? = null,
    @SerializedName("isExcludedFromReport")
    val isExcludedFromReport: Boolean? = null,
)
