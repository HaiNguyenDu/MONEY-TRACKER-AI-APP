package com.example.moneytrackerai.feature.location.domain.usecase

import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.feature.location.domain.model.TransactionLocation
import com.example.moneytrackerai.feature.location.domain.repository.PlacesRepository
import javax.inject.Inject

class GetPlaceDetailUseCase @Inject constructor(
    private val repository: PlacesRepository,
) {
    suspend operator fun invoke(placeId: String): AppResult<TransactionLocation> {
        return repository.getPlaceDetail(placeId = placeId.trim())
    }
}
