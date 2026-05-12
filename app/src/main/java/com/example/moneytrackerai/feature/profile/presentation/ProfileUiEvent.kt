package com.example.moneytrackerai.feature.profile.presentation

import com.example.moneytrackerai.feature.profile.domain.model.AppLanguage

sealed interface ProfileUiEvent {
    data object OnHeaderActionClick : ProfileUiEvent
    data object OnEditProfileClick : ProfileUiEvent
    data object OnUpgradePlanClick : ProfileUiEvent
    data object OnMyWalletsClick : ProfileUiEvent
    data object OnDefaultWalletClick : ProfileUiEvent
    data object OnDefaultCurrencyClick : ProfileUiEvent
    data object OnBudgetWarningClick : ProfileUiEvent
    data object OnLanguageClick : ProfileUiEvent
    data object OnLanguagePickerDismiss : ProfileUiEvent
    data class OnLanguageApplied(val language: AppLanguage) : ProfileUiEvent
    data object OnThemeClick : ProfileUiEvent
    data object OnDateFormatClick : ProfileUiEvent
    data object OnNumberFormatClick : ProfileUiEvent
    data class OnAiBillScanChanged(val enabled: Boolean) : ProfileUiEvent
    data class OnAiCategorySuggestionsChanged(val enabled: Boolean) : ProfileUiEvent
    data class OnSmartSpendingInsightsChanged(val enabled: Boolean) : ProfileUiEvent
    data class OnBiometricLoginChanged(val enabled: Boolean) : ProfileUiEvent
    data class OnAppLockChanged(val enabled: Boolean) : ProfileUiEvent
    data object OnChangePasswordClick : ProfileUiEvent
    data object OnManageSessionsClick : ProfileUiEvent
    data object OnExportDataClick : ProfileUiEvent
    data object OnPrivacyPolicyClick : ProfileUiEvent
    data object OnTermsClick : ProfileUiEvent
    data object OnClearCacheClick : ProfileUiEvent
    data object OnHelpCenterClick : ProfileUiEvent
    data object OnSendFeedbackClick : ProfileUiEvent
    data object OnRateAppClick : ProfileUiEvent
    data object OnLogoutClick : ProfileUiEvent
    data object OnConfirmLogout : ProfileUiEvent
    data object OnDismissLogoutDialog : ProfileUiEvent
    data object OnDeleteAccountClick : ProfileUiEvent
    data object OnConfirmDeleteAccount : ProfileUiEvent
    data object OnDismissDeleteAccountDialog : ProfileUiEvent
}
