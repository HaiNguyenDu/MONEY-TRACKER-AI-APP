package com.example.moneytrackerai.feature.wallet.presentation.component

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.feature.wallet.domain.model.WalletIcon
import com.example.moneytrackerai.feature.wallet.domain.model.WalletType
import com.example.moneytrackerai.feature.wallet.presentation.add.WalletThemeColor

@DrawableRes
fun WalletIcon.drawableRes(): Int {
    return when (this) {
        WalletIcon.Cash -> R.drawable.ic_wallet_cash
        WalletIcon.Bank -> R.drawable.ic_wallet_bank
        WalletIcon.EWallet -> R.drawable.ic_wallet_phone
        WalletIcon.Savings -> R.drawable.ic_wallet_savings
        WalletIcon.CreditCard -> R.drawable.ic_wallet_card
    }
}

@StringRes
fun WalletIcon.contentDescriptionRes(): Int {
    return when (this) {
        WalletIcon.Cash -> R.string.wallet_icon_cash
        WalletIcon.Bank -> R.string.wallet_icon_bank
        WalletIcon.EWallet -> R.string.wallet_icon_e_wallet
        WalletIcon.Savings -> R.string.wallet_icon_savings
        WalletIcon.CreditCard -> R.string.wallet_icon_credit_card
    }
}

fun WalletType.defaultIcon(): WalletIcon {
    return when (this) {
        WalletType.Cash -> WalletIcon.Cash
        WalletType.BankAccount -> WalletIcon.Bank
        WalletType.EWallet -> WalletIcon.EWallet
        WalletType.Savings -> WalletIcon.Savings
        WalletType.CreditCard -> WalletIcon.CreditCard
    }
}

@DrawableRes
fun WalletType.drawableRes(): Int = defaultIcon().drawableRes()

@StringRes
fun WalletType.labelRes(): Int {
    return when (this) {
        WalletType.Cash -> R.string.wallet_type_cash
        WalletType.BankAccount -> R.string.wallet_type_bank_account
        WalletType.EWallet -> R.string.wallet_type_e_wallet
        WalletType.Savings -> R.string.wallet_type_savings
        WalletType.CreditCard -> R.string.wallet_type_credit_card
    }
}

fun WalletThemeColor.toAccentColor(): Color {
    return when (this) {
        WalletThemeColor.Purple -> MtColors.Primary
        WalletThemeColor.Pink -> MtColors.SecondaryAccent
        WalletThemeColor.Blue -> MtColors.AccentBlue
        WalletThemeColor.Green -> MtColors.Success
        WalletThemeColor.Amber -> MtColors.Warning
        WalletThemeColor.Orange -> MtColors.Danger
        WalletThemeColor.Dark -> MtColors.SurfaceCardAlt
    }
}
