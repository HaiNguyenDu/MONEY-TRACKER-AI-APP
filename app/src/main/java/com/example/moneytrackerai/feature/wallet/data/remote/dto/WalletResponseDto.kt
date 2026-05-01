package com.example.moneytrackerai.feature.wallet.data.remote.dto

data class WalletResponseDto(
    val id: String?,
    val name: String?,
    val type: String?,
    val icon: String?,
    val description: String?,
    val balance: String?,
    val currencyCode: String?,
    val color:String?,
    val isDefault: Boolean?,
    val isExcludedFromReport: Boolean?,
    val createdAt: String?,
    val updatedAt: String?,
)
