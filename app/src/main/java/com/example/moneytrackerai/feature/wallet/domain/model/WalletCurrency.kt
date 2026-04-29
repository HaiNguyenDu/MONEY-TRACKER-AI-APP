package com.example.moneytrackerai.feature.wallet.domain.model

enum class WalletCurrency(val code: String) {
    VND("VND"),
    USD("USD"),
    EUR("EUR");

    companion object {
        fun fromCode(code: String?): WalletCurrency {
            return entries.firstOrNull { it.code == code } ?: VND
        }
    }
}
