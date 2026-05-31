package com.example.moneytrackerai.feature.ai_chat.presentation

import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.core.datastore.AppPreferencesDataStore
import com.example.moneytrackerai.core.locale.BackendLocale
import com.example.moneytrackerai.feature.category.domain.usecase.GetCategoriesUseCase
import com.example.moneytrackerai.feature.report.domain.usecase.GetReportByCategoryUseCase
import com.example.moneytrackerai.feature.report.domain.usecase.GetReportOverviewUseCase
import kotlinx.coroutines.flow.first

internal class AiChatMessageEnricher(
    private val getCategoriesUseCase: GetCategoriesUseCase,
    private val getReportOverviewUseCase: GetReportOverviewUseCase,
    private val getReportByCategoryUseCase: GetReportByCategoryUseCase,
    private val appPreferencesDataStore: AppPreferencesDataStore,
) {
    private var localizedCategoryNamesById: Map<String, String>? = null

    suspend fun localizeCategoryLabels(
        messages: List<AiChatMessageUiModel>,
    ): List<AiChatMessageUiModel> {
        if (messages.none { it.draftTransaction?.categoryId != null || it.draftBudget?.categoryId != null }) {
            return messages
        }
        val localizedCategoryNames = localizedCategoryNamesById()
        if (localizedCategoryNames.isEmpty()) return messages
        return messages.map { it.withLocalizedCategoryLabels(localizedCategoryNames) }
    }

    suspend fun localizeCategoryLabels(
        message: AiChatMessageUiModel,
    ): AiChatMessageUiModel {
        if (message.draftTransaction?.categoryId == null && message.draftBudget?.categoryId == null) {
            return message
        }
        val localizedCategoryNames = localizedCategoryNamesById()
        if (localizedCategoryNames.isEmpty()) return message
        return message.withLocalizedCategoryLabels(localizedCategoryNames)
    }

    suspend fun currentBackendLocale(): String {
        val languageCode = appPreferencesDataStore.observePreferences()
            .first()
            .selectedLanguageCode
        return BackendLocale.fromLanguageCode(languageCode)
    }

    suspend fun enrichBudgetDraftSpending(
        messages: List<AiChatMessageUiModel>,
    ): List<AiChatMessageUiModel> {
        if (messages.none { it.draftBudget != null }) return messages
        val cache = mutableMapOf<String, BudgetDraftSpendingPreview?>()
        return messages.map { message ->
            val draft = message.draftBudget ?: return@map message
            val key = draft.spendingLookupKey() ?: return@map message
            val preview = cache.getOrPut(key) { loadBudgetDraftSpending(draft) } ?: return@map message
            message.copy(draftBudget = draft.withSpending(preview))
        }
    }

    suspend fun enrichBudgetDraftSpending(
        message: AiChatMessageUiModel,
    ): AiChatMessageUiModel {
        val draft = message.draftBudget ?: return message
        val preview = loadBudgetDraftSpending(draft) ?: return message
        return message.copy(draftBudget = draft.withSpending(preview))
    }

    private suspend fun localizedCategoryNamesById(): Map<String, String> {
        localizedCategoryNamesById?.let { return it }
        val names = when (val result = getCategoriesUseCase(includeChildren = true)) {
            is AppResult.Success -> result.data.flattenCategories()
                .associate { category -> category.id to category.displayName }
            is AppResult.Error -> emptyMap()
        }
        localizedCategoryNamesById = names
        return names
    }

    private suspend fun loadBudgetDraftSpending(
        draft: AiBudgetDraftUiModel,
    ): BudgetDraftSpendingPreview? {
        val startDate = draft.startDate?.takeIf { it.isNotBlank() } ?: return null
        val endDate = draft.endDate?.takeIf { it.isNotBlank() } ?: return null
        val period = draft.periodType?.takeIf { it.isNotBlank() }
        val currencyCode = draft.currencyCode.takeIf { it.isNotBlank() }

        val categoryId = draft.categoryId?.takeIf { it.isNotBlank() }
        val categoryLookupName = draft.categoryDisplayName?.takeIf { it.isNotBlank() }
            ?: draft.categoryName
        if (categoryId != null || categoryLookupName.isNullOrBlank()) {
            return when (
                val result = getReportOverviewUseCase(
                    startDate = startDate,
                    endDate = endDate,
                    period = period,
                    categoryId = categoryId,
                    currencyCode = currencyCode,
                    includeExcludedFromReport = false,
                )
            ) {
                is AppResult.Success -> BudgetDraftSpendingPreview(
                    spentAmount = result.data.totalExpense,
                    currencyCode = result.data.currencyCode.ifBlank { draft.currencyCode },
                )
                is AppResult.Error -> null
            }
        }

        return when (
            val result = getReportByCategoryUseCase(
                startDate = startDate,
                endDate = endDate,
                type = "expense",
                limit = BudgetDraftCategoryLookupLimit,
                period = period,
                currencyCode = currencyCode,
                includeExcludedFromReport = false,
            )
        ) {
            is AppResult.Success -> {
                val targetName = categoryLookupName.normalizedCategoryName()
                val category = result.data.firstOrNull { category ->
                    category.id == draft.categoryId || category.name.normalizedCategoryName() == targetName
                } ?: return null
                BudgetDraftSpendingPreview(
                    spentAmount = category.amount,
                    currencyCode = category.currencyCode.ifBlank { draft.currencyCode },
                )
            }
            is AppResult.Error -> null
        }
    }
}

private const val BudgetDraftCategoryLookupLimit = 100
