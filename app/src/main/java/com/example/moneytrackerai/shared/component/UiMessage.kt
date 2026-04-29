package com.example.moneytrackerai.shared.component

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.moneytrackerai.R

enum class UiMessage(@StringRes val stringResId: Int) {
    AuthEmailRequired(R.string.auth_error_email_required),
    AuthIdentifierRequired(R.string.auth_error_identifier_required),
    AuthPasswordRequired(R.string.auth_error_password_required),
    AuthFullNameRequired(R.string.auth_error_full_name_required),
    AuthPasswordsDoNotMatch(R.string.auth_error_password_not_match),
    AuthGoogleSignInLater(R.string.auth_google_sign_in_later),
    AuthGoogleSignUpLater(R.string.auth_google_sign_up_later),
    WalletNameRequired(R.string.wallet_error_name_required),
    WalletBalanceRequired(R.string.wallet_error_balance_required),
    WalletBalanceInvalid(R.string.wallet_error_balance_invalid),
    WalletCreated(R.string.notification_wallet_created),
}

@Composable
fun UiMessage.localizedString(): String {
    return stringResource(id = stringResId)
}
