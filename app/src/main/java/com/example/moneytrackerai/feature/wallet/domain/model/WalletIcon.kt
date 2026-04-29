package com.example.moneytrackerai.feature.wallet.domain.model

enum class WalletIcon(val key: String) {
    Cash("cash"),
    Bank("bank"),
    EWallet("e_wallet"),
    Savings("savings"),
    CreditCard("credit_card");

    companion object {
        fun fromKey(key: String?): WalletIcon {
            return entries.firstOrNull { it.key == key } ?: Cash
        }
    }
}
