package com.example.moneytrackerai.feature.location.data.repository

import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.feature.location.data.mapper.toPlaceSuggestions
import com.example.moneytrackerai.feature.location.data.mapper.toTransactionLocationResult
import com.example.moneytrackerai.feature.location.data.remote.PlacesRemoteDataSource
import com.example.moneytrackerai.feature.location.domain.model.PlaceSuggestion
import com.example.moneytrackerai.feature.location.domain.model.TransactionLocation
import com.example.moneytrackerai.feature.location.domain.repository.PlacesRepository
import javax.inject.Inject

class PlacesRepositoryImpl @Inject constructor(
    private val remoteDataSource: PlacesRemoteDataSource,
) : PlacesRepository {
    override suspend fun searchSuggestions(query: String, limit: Int): AppResult<List<PlaceSuggestion>> {
        return when (val result = remoteDataSource.autocomplete(query = query, limit = limit)) {
            is AppResult.Success -> AppResult.Success(result.data.toPlaceSuggestions())
            is AppResult.Error -> result
        }
    }

    override suspend fun getPlaceDetail(placeId: String): AppResult<TransactionLocation> {
        return when (val result = remoteDataSource.detail(placeId = placeId)) {
            is AppResult.Success -> result.data.toTransactionLocationResult()
            is AppResult.Error -> result
        }
    }
}
