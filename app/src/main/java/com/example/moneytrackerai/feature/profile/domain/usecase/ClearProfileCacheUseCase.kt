package com.example.moneytrackerai.feature.profile.domain.usecase

import com.example.moneytrackerai.feature.profile.domain.repository.ProfileRepository
import javax.inject.Inject

class ClearProfileCacheUseCase @Inject constructor(
    private val profileRepository: ProfileRepository,
) {
    suspend operator fun invoke(): String = profileRepository.clearCache()
}
