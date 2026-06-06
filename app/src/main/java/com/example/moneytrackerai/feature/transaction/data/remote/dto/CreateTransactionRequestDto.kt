package com.example.moneytrackerai.feature.transaction.data.remote.dto

import com.google.gson.annotations.SerializedName
import com.google.gson.JsonElement

data class CreateTransactionRequestDto(
    @SerializedName("title")
    val title: String?,
    @SerializedName("description")
    val description: String?,
    @SerializedName("type")
    val type: String,
    @SerializedName("amount")
    val amount: String,
    @SerializedName("currencyCode")
    val currencyCode: String,
    @SerializedName("date")
    val date: String,
    @SerializedName("note")
    val note: String?,
    @SerializedName("imageUrls")
    val imageUrls: List<String>,
    @SerializedName("isExcludedFromReport")
    val isExcludedFromReport: Boolean,
    @SerializedName("exchangeRate")
    val exchangeRate: String?,
    @SerializedName("rawAmount")
    val rawAmount: String?,
    @SerializedName("rawCurrencyCode")
    val rawCurrencyCode: String?,
    @SerializedName("walletId")
    val walletId: String,
    @SerializedName("categoryId")
    val categoryId: String?,
    @SerializedName("locationId")
    val locationId: String?,
    @SerializedName("placeId")
    val placeId: String?,
    @SerializedName("location")
    val location: JsonElement?,
    @SerializedName("items")
    val items: List<CreateTransactionItemRequestDto>,
)

data class CreateTransactionItemRequestDto(
    @SerializedName("name")
    val name: String,
    @SerializedName("quantity")
    val quantity: Int,
    @SerializedName("unitPrice")
    val unitPrice: String,
    @SerializedName("amount")
    val amount: String,
    @SerializedName("note")
    val note: String?,
    @SerializedName("categoryId")
    val categoryId: String?,
)

data class UpdateTransactionRequestDto(
    @SerializedName("title")
    val title: String?,
    @SerializedName("description")
    val description: String?,
    @SerializedName("type")
    val type: String,
    @SerializedName("amount")
    val amount: String,
    @SerializedName("currencyCode")
    val currencyCode: String,
    @SerializedName("date")
    val date: String,
    @SerializedName("note")
    val note: String?,
    @SerializedName("imageUrls")
    val imageUrls: List<String>,
    @SerializedName("isExcludedFromReport")
    val isExcludedFromReport: Boolean,
    @SerializedName("walletId")
    val walletId: String,
    @SerializedName("categoryId")
    val categoryId: String?,
    @SerializedName("locationId")
    val locationId: String?,
    @SerializedName("placeId")
    val placeId: String?,
    @SerializedName("location")
    val location: JsonElement?,
    @SerializedName("items")
    val items: List<CreateTransactionItemRequestDto>,
)
