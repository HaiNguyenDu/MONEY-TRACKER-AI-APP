package com.example.moneytrackerai.feature.profile.domain.repository

import com.example.moneytrackerai.feature.profile.domain.model.AppLanguage
import com.example.moneytrackerai.feature.profile.domain.model.ProfilePreferences
import kotlinx.coroutines.flow.Flow

interface ProfileRepository {
    fun observePreferences(): Flow<ProfilePreferences>
    suspend fun updateLanguage(language: AppLanguage)
    suspend fun updateAiBillScanEnabled(enabled: Boolean)
    suspend fun updateAiCategorySuggestionsEnabled(enabled: Boolean)
    suspend fun updateSmartSpendingInsightsEnabled(enabled: Boolean)
    suspend fun updateBiometricLoginEnabled(enabled: Boolean)
    suspend fun updateAppLockEnabled(enabled: Boolean)
    suspend fun clearCache(): String
    suspend fun getCacheSizeText(): String
    fun getAppVersion(): String
}
