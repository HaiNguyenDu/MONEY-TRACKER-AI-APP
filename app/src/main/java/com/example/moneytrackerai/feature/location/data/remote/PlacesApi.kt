package com.example.moneytrackerai.feature.location.data.remote

import com.google.gson.JsonElement
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface PlacesApi {
    @GET("places/autocomplete")
    suspend fun autocomplete(
        @Query("query") query: String,
        @Query("limit") limit: Int,
    ): Response<JsonElement>

    @GET("places/detail")
    suspend fun detail(
        @Query("placeId") placeId: String,
    ): Response<JsonElement>
}
