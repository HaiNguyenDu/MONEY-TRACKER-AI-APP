package com.example.moneytrackerai.feature.profile.domain.usecase

import com.example.moneytrackerai.feature.profile.domain.repository.ProfileRepository
import javax.inject.Inject

class GetProfileMetaUseCase @Inject constructor(
    private val profileRepository: ProfileRepository,
) {
    suspend fun getCacheSizeText(): String = profileRepository.getCacheSizeText()
    fun getAppVersion(): String = profileRepository.getAppVersion()
}
