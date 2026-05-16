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
    WalletUpdated(R.string.notification_wallet_updated),
    WalletDeleted(R.string.notification_wallet_deleted),
    WalletDeleteDefaultBlocked(R.string.wallet_detail_delete_default_blocked),
    BudgetNameRequired(R.string.budget_error_name_required),
    BudgetAmountRequired(R.string.budget_error_amount_required),
    BudgetAmountInvalid(R.string.budget_error_amount_invalid),
    BudgetCategoryRequired(R.string.budget_error_category_required),
    BudgetCreated(R.string.notification_budget_created),
    BudgetDeleted(R.string.notification_budget_deleted),
    BudgetDeleteFailed(R.string.notification_budget_delete_failed),
    BudgetUpdated(R.string.notification_budget_updated),
    BudgetAiSuggestionReady(R.string.notification_budget_ai_suggestion_ready),
    BudgetAutoCreateUnavailable(R.string.budget_detail_auto_create_unavailable_message),
    ProfileNotificationsComingSoon(R.string.profile_notifications_coming_soon),
    ProfileEditComingSoon(R.string.profile_edit_coming_soon),
    ProfileUpgradeComingSoon(R.string.profile_upgrade_coming_soon),
    ProfileCurrencyComingSoon(R.string.profile_currency_coming_soon),
    ProfileBudgetWarningComingSoon(R.string.profile_budget_warning_coming_soon),
    ProfileThemeComingSoon(R.string.profile_theme_coming_soon),
    ProfileDateFormatComingSoon(R.string.profile_date_format_coming_soon),
    ProfileNumberFormatComingSoon(R.string.profile_number_format_coming_soon),
    ProfileChangePasswordComingSoon(R.string.profile_change_password_coming_soon),
    ProfileManageSessionsComingSoon(R.string.profile_manage_sessions_coming_soon),
    ProfileExportComingSoon(R.string.profile_export_data_coming_soon),
    ProfilePrivacyComingSoon(R.string.profile_privacy_coming_soon),
    ProfileTermsComingSoon(R.string.profile_terms_coming_soon),
    ProfileHelpCenterComingSoon(R.string.profile_help_center_coming_soon),
    ProfileFeedbackComingSoon(R.string.profile_feedback_coming_soon),
    ProfileRateAppComingSoon(R.string.profile_rate_app_coming_soon),
    ProfileDeleteAccountComingSoon(R.string.profile_delete_account_coming_soon),
    ProfileLanguageApplied(R.string.profile_language_applied),
    ProfileCacheCleared(R.string.profile_cache_cleared),
    ProfileBiometricInformational(R.string.profile_biometric_informational),
    ProfileAppLockInformational(R.string.profile_app_lock_informational),
    LanguageSelectionSaveFailed(R.string.language_selection_save_failed),
    TransactionNoBillImage(R.string.transaction_detail_no_bill_image),
    TransactionDeleteFailed(R.string.transaction_detail_delete_failed),
    TransactionEditComingSoon(R.string.transaction_detail_edit_coming_soon),
}

@Composable
fun UiMessage.localizedString(): String {
    return stringResource(id = stringResId)
}
