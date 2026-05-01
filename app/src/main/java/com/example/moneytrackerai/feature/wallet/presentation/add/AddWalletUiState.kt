package com.example.moneytrackerai.feature.wallet.presentation.add

enum class WalletThemeColor(val key: String) {
    Purple("purple"),
    Pink("pink"),
    Blue("blue"),
    Green("green"),
    Orange("orange"),
    Dark("dark"),
    Amber("amber");

    companion object {
        fun fromKey(key: String): WalletThemeColor {
            return entries.firstOrNull { it.key == key } ?: Purple
        }
    }
}
