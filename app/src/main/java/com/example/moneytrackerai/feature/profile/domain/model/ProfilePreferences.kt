package com.example.moneytrackerai.feature.profile.domain.model

import com.example.moneytrackerai.core.model.AppLanguage

data class ProfilePreferences(
    val language: AppLanguage,
    val aiBillScanEnabled: Boolean,
    val aiCategorySuggestionsEnabled: Boolean,
    val smartSpendingInsightsEnabled: Boolean,
    val biometricLoginEnabled: Boolean,
    val appLockEnabled: Boolean,
)
