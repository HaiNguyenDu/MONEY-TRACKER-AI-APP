package com.example.moneytrackerai.feature.wallet.domain.model

enum class WalletType(val key: String) {
    Cash("cash"),
    BankAccount("bank_account"),
    EWallet("e_wallet"),
    Savings("savings"),
    CreditCard("credit_card");

    companion object {
        fun fromKey(key: String?): WalletType {
            return entries.firstOrNull { it.key == key } ?: Cash
        }
    }
}
