package com.example.moneytrackerai.feature.settings.domain.usecase

import com.example.moneytrackerai.feature.settings.domain.repository.AppSettingsRepository
import javax.inject.Inject

class ObserveAppSettingsUseCase @Inject constructor(
    private val appSettingsRepository: AppSettingsRepository,
) {
    operator fun invoke() = appSettingsRepository.appSettings
}
