package com.example.moneytrackerai.feature.profile.domain.usecase

import com.example.moneytrackerai.feature.profile.domain.model.AppLanguage
import com.example.moneytrackerai.feature.profile.domain.repository.ProfileRepository
import javax.inject.Inject

class UpdateProfilePreferencesUseCase @Inject constructor(
    private val profileRepository: ProfileRepository,
) {
    suspend fun updateLanguage(language: AppLanguage) = profileRepository.updateLanguage(language)
    suspend fun updateAiBillScanEnabled(enabled: Boolean) = profileRepository.updateAiBillScanEnabled(enabled)
    suspend fun updateAiCategorySuggestionsEnabled(enabled: Boolean) = profileRepository.updateAiCategorySuggestionsEnabled(enabled)
    suspend fun updateSmartSpendingInsightsEnabled(enabled: Boolean) = profileRepository.updateSmartSpendingInsightsEnabled(enabled)
    suspend fun updateBiometricLoginEnabled(enabled: Boolean) = profileRepository.updateBiometricLoginEnabled(enabled)
    suspend fun updateAppLockEnabled(enabled: Boolean) = profileRepository.updateAppLockEnabled(enabled)
}
