package com.example.moneytrackerai.feature.category.data.repository

import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.core.datastore.AppPreferencesDataStore
import com.example.moneytrackerai.core.locale.BackendLocale
import com.example.moneytrackerai.core.model.Category
import com.example.moneytrackerai.core.model.CategoryType
import com.example.moneytrackerai.feature.category.data.mapper.toDomain
import com.example.moneytrackerai.feature.category.data.remote.CategoryRemoteDataSource
import com.example.moneytrackerai.feature.category.domain.repository.CategoryRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.first

class CategoryRepositoryImpl @Inject constructor(
    private val remoteDataSource: CategoryRemoteDataSource,
    private val appPreferencesDataStore: AppPreferencesDataStore,
) : CategoryRepository {
    override suspend fun getCategories(
        type: CategoryType?,
        includeChildren: Boolean,
    ): AppResult<List<Category>> {
        val locale = BackendLocale.fromLanguageCode(
            appPreferencesDataStore.observePreferences().first().selectedLanguageCode,
        )
        return when (
            val result = remoteDataSource.getCategories(
                type = type?.key,
                includeChildren = includeChildren,
                locale = locale,
            )
        ) {
            is AppResult.Success -> AppResult.Success(result.data.data.orEmpty().mapNotNull { it?.toDomain() })
            is AppResult.Error -> result
        }
    }
}
