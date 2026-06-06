package com.example.moneytrackerai.feature.location.domain.usecase

import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.feature.location.domain.model.PlaceSuggestion
import com.example.moneytrackerai.feature.location.domain.repository.PlacesRepository
import javax.inject.Inject

class SearchPlaceSuggestionsUseCase @Inject constructor(
    private val repository: PlacesRepository,
) {
    suspend operator fun invoke(query: String, limit: Int = 8): AppResult<List<PlaceSuggestion>> {
        val cleaned = query.trim()
        if (cleaned.length < 2) return AppResult.Success(emptyList())
        return repository.searchSuggestions(query = cleaned, limit = limit)
    }
}
