package com.example.moneytrackerai.feature.profile.domain.usecase

import com.example.moneytrackerai.feature.profile.domain.repository.ProfileRepository
import javax.inject.Inject

class ObserveProfilePreferencesUseCase @Inject constructor(
    private val profileRepository: ProfileRepository,
) {
    operator fun invoke() = profileRepository.observePreferences()
}
