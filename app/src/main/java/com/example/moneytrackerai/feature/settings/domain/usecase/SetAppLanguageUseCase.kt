package com.example.moneytrackerai.feature.settings.domain.usecase

import com.example.moneytrackerai.core.model.AppLanguage
import com.example.moneytrackerai.feature.settings.domain.repository.AppSettingsRepository
import javax.inject.Inject

class SetAppLanguageUseCase @Inject constructor(
    private val appSettingsRepository: AppSettingsRepository,
) {
    suspend operator fun invoke(language: AppLanguage) {
        appSettingsRepository.setLanguage(language)
    }
}
