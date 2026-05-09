package com.example.moneytrackerai.feature.category.data.repository

import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.core.model.Category
import com.example.moneytrackerai.core.model.CategoryType
import com.example.moneytrackerai.feature.category.data.mapper.toDomain
import com.example.moneytrackerai.feature.category.data.remote.CategoryRemoteDataSource
import com.example.moneytrackerai.feature.category.domain.repository.CategoryRepository
import javax.inject.Inject

class CategoryRepositoryImpl @Inject constructor(
    private val remoteDataSource: CategoryRemoteDataSource,
) : CategoryRepository {
    override suspend fun getCategories(
        type: CategoryType?,
        includeChildren: Boolean,
    ): AppResult<List<Category>> {
        return when (
            val result = remoteDataSource.getCategories(
                type = type?.key,
                includeChildren = includeChildren,
            )
        ) {
            is AppResult.Success -> AppResult.Success(result.data.data.orEmpty().mapNotNull { it?.toDomain() })
            is AppResult.Error -> result
        }
    }
}
