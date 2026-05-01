package com.example.moneytrackerai.feature.wallet.domain.model

import java.math.BigDecimal

data class Wallet(
    val id: String,
    val name: String,
    val type: WalletType,
    val icon: String?,
    val description: String?,
    val balance: BigDecimal,
    val currencyCode: String,
    val color: String,
    val isDefault: Boolean,
    val isExcludedFromReport: Boolean,
)
