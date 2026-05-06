package com.example.moneytrackerai.feature.category.domain.repository

import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.core.model.Category
import com.example.moneytrackerai.core.model.CategoryType

interface CategoryRepository {
    suspend fun getCategories(
        type: CategoryType? = null,
        includeChildren: Boolean = true,
    ): AppResult<List<Category>>
}
