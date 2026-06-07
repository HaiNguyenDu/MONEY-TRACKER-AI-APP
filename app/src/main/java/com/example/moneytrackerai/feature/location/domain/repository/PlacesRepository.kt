package com.example.moneytrackerai.feature.location.domain.repository

import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.feature.location.domain.model.PlaceSuggestion
import com.example.moneytrackerai.feature.location.domain.model.TransactionLocation

interface PlacesRepository {
    suspend fun searchSuggestions(query: String, limit: Int): AppResult<List<PlaceSuggestion>>

    suspend fun getPlaceDetail(placeId: String): AppResult<TransactionLocation>
}
