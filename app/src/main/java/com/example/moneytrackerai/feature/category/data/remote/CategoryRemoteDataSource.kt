package com.example.moneytrackerai.feature.category.data.remote

import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.core.network.safeApiCall
import com.example.moneytrackerai.feature.category.data.remote.dto.CategoriesResponseDto
import javax.inject.Inject

class CategoryRemoteDataSource @Inject constructor(
    private val api: CategoryApi,
) {
    suspend fun getCategories(
        type: String?,
        includeChildren: Boolean,
    ): AppResult<CategoriesResponseDto> {
        return safeApiCall {
            api.getCategories(
                type = type,
                includeChildren = includeChildren,
            )
        }
    }
}
