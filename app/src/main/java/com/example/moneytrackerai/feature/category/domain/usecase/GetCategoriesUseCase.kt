package com.example.moneytrackerai.feature.category.domain.usecase

import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.core.model.Category
import com.example.moneytrackerai.core.model.CategoryType
import com.example.moneytrackerai.feature.category.domain.repository.CategoryRepository
import javax.inject.Inject

class GetCategoriesUseCase @Inject constructor(
    private val repository: CategoryRepository,
) {
    suspend operator fun invoke(
        type: CategoryType? = null,
        includeChildren: Boolean = true,
    ): AppResult<List<Category>> {
        return repository.getCategories(
            type = type,
            includeChildren = includeChildren,
        )
    }
}
