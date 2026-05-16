package com.example.moneytrackerai.feature.profile.presentation

import com.example.moneytrackerai.core.model.AppLanguage

data class ProfileUiState(
    val isLoading: Boolean = true,
    val userName: String = "",
    val email: String = "",
    val avatarUrl: String? = null,
    val initials: String = "U",
    val planLabel: String = "FREE PLAN",
    val defaultWalletName: String = "Not set",
    val currencyLabel: String = "VND (₫)",
    val language: AppLanguage = AppLanguage.English,
    val languageLabel: String = AppLanguage.English.nativeName,
    val themeLabel: String = "Dark",
    val dateFormatLabel: String = "DD/MM/YYYY",
    val numberFormatLabel: String = "1,000.00",
    val budgetWarningLabel: String = "Notify at 80% usage",
    val aiBillScanEnabled: Boolean = true,
    val aiCategorySuggestionsEnabled: Boolean = true,
    val smartSpendingInsightsEnabled: Boolean = true,
    val biometricLoginEnabled: Boolean = false,
    val appLockEnabled: Boolean = false,
    val cacheSizeText: String = "0 B",
    val appVersion: String = "1.0",
    val isLanguageSheetVisible: Boolean = false,
    val isApplyingLanguage: Boolean = false,
    val showLogoutDialog: Boolean = false,
    val showDeleteAccountDialog: Boolean = false,
)
