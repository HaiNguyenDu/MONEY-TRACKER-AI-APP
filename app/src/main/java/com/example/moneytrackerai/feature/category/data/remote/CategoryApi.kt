package com.example.moneytrackerai.feature.category.data.remote

import com.example.moneytrackerai.feature.category.data.remote.dto.CategoriesResponseDto
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface CategoryApi {
    @GET("categories")
    suspend fun getCategories(
        @Query("type") type: String? = null,
        @Query("includeChildren") includeChildren: Boolean = true,
    ): Response<CategoriesResponseDto>
}
