package com.example.moneytrackerai.feature.location.data.remote

import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.core.network.safeApiCall
import com.google.gson.JsonElement
import javax.inject.Inject

class PlacesRemoteDataSource @Inject constructor(
    private val api: PlacesApi,
) {
    suspend fun autocomplete(query: String, limit: Int): AppResult<JsonElement> {
        return safeApiCall { api.autocomplete(query = query, limit = limit) }
    }

    suspend fun detail(placeId: String): AppResult<JsonElement> {
        return safeApiCall { api.detail(placeId = placeId) }
    }
}
