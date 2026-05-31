package com.example.moneytrackerai.feature.budget_report.data.mapper

import com.example.moneytrackerai.core.locale.CategoryDisplayNameLocalizer
import com.example.moneytrackerai.feature.budget_report.data.remote.dto.BudgetCategoryDto
import com.example.moneytrackerai.feature.budget_report.data.remote.dto.BudgetResponseDto
import com.example.moneytrackerai.feature.budget_report.data.remote.dto.BudgetSummaryResponseDto
import com.example.moneytrackerai.feature.budget_report.data.remote.dto.BudgetsListResponseDto
import com.example.moneytrackerai.feature.budget_report.data.remote.dto.CategoryBudgetResponseDto
import com.example.moneytrackerai.feature.budget_report.data.remote.dto.TotalBudgetSummaryDto
import com.example.moneytrackerai.feature.budget_report.domain.model.Budget
import com.example.moneytrackerai.feature.budget_report.domain.model.BudgetCategory
import com.example.moneytrackerai.feature.budget_report.domain.model.BudgetSummary
import com.example.moneytrackerai.feature.budget_report.domain.model.CategoryBudget
import com.example.moneytrackerai.feature.budget_report.domain.model.TotalBudgetSummary
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import java.math.BigDecimal

fun JsonElement.toBudgetSummaryResponseDto(): BudgetSummaryResponseDto {
    val root = normalizedObject()
    val summary = root.objectMember("summary") ?: root
    return BudgetSummaryResponseDto(
        totalBudget = summary.objectMember("totalBudget")?.toTotalBudgetSummaryDto(),
        categoryBudgets = summary.arrayMember("categoryBudgets") { it.toCategoryBudgetResponseDto() },
        exceededBudgets = summary.arrayMember("exceededBudgets") { it.toCategoryBudgetResponseDto() },
        warningCount = summary.intMember("warningCount"),
    )
}

fun JsonElement.toBudgetsListResponseDto(): BudgetsListResponseDto {
    val budgets = when {
        isJsonArray -> asJsonArray.mapNotNull { it.asBudgetResponseDtoOrNull() }
        isJsonObject -> {
            val root = asJsonObject
            root.arrayMember("data") { it.asBudgetResponseDtoOrNull() }
                .ifEmpty { root.arrayMember("items") { it.asBudgetResponseDtoOrNull() } }
                .ifEmpty { root.arrayMember("budgets") { it.asBudgetResponseDtoOrNull() } }
                .ifEmpty {
                    root.objectMember("data")
                        ?.arrayMember("items") { it.asBudgetResponseDtoOrNull() }
                        .orEmpty()
                }
                .ifEmpty {
                    root.objectMember("data")
                        ?.arrayMember("budgets") { it.asBudgetResponseDtoOrNull() }
                        .orEmpty()
                }
        }
        else -> emptyList()
    }
    return BudgetsListResponseDto(budgets = budgets)
}

fun JsonElement.toBudgetResponseDto(): BudgetResponseDto {
    return normalizedObject().asBudgetResponseDtoOrNull() ?: BudgetResponseDto(
        id = null,
        name = null,
        amount = null,
        currencyCode = null,
        period = null,
        startDate = null,
        endDate = null,
        categoryId = null,
        category = null,
        spentAmount = null,
        remainingAmount = null,
        exceededAmount = null,
        progressPercent = null,
        isExceeded = null,
        createdAt = null,
        updatedAt = null,
        deletedAt = null,
    )
}

fun BudgetSummaryResponseDto.toDomain(): BudgetSummary {
    return BudgetSummary(
        totalBudget = totalBudget?.toDomain(),
        categoryBudgets = categoryBudgets.map { it.toDomain(defaultCurrencyCode = totalBudget?.currencyCode) },
        exceededBudgets = exceededBudgets.map { it.toDomain(defaultCurrencyCode = totalBudget?.currencyCode) },
        warningCount = warningCount ?: exceededBudgets.size,
    )
}

fun BudgetResponseDto.toDomain(): Budget {
    return Budget(
        id = id.orEmpty(),
        name = name.orEmpty(),
        amount = amount.toMoneyOrZero(),
        currencyCode = currencyCode ?: "VND",
        period = period.orEmpty(),
        startDate = startDate,
        endDate = endDate,
        categoryId = categoryId,
        category = category?.toDomain(),
        spentAmount = spentAmount.toMoneyOrZero(),
        remainingAmount = remainingAmount.toMoneyOrZero(),
        exceededAmount = exceededAmount.toMoneyOrZero(),
        progressPercent = progressPercent ?: 0.0,
        isExceeded = isExceeded == true,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )
}

private fun TotalBudgetSummaryDto.toDomain(): TotalBudgetSummary {
    return TotalBudgetSummary(
        budgetAmount = budgetAmount.toMoneyOrZero(),
        spentAmount = spentAmount.toMoneyOrZero(),
        remainingAmount = remainingAmount.toMoneyOrZero(),
        exceededAmount = exceededAmount.toMoneyOrZero(),
        progressPercent = progressPercent ?: 0.0,
        isExceeded = isExceeded == true,
        currencyCode = currencyCode ?: "VND",
    )
}

private fun CategoryBudgetResponseDto.toDomain(defaultCurrencyCode: String?): CategoryBudget {
    return CategoryBudget(
        id = id.orEmpty(),
        name = name.orEmpty().ifBlank { category?.name.orEmpty() },
        displayName = displayName.takeIfNotBlank()
            ?: category?.displayName?.takeIfNotBlank()
            ?: name.takeIfNotBlank()
            ?: category?.name.orEmpty(),
        category = category?.toDomain(),
        budgetAmount = budgetAmount.toMoneyOrZero(),
        spentAmount = spentAmount.toMoneyOrZero(),
        remainingAmount = remainingAmount.toMoneyOrZero(),
        exceededAmount = exceededAmount.toMoneyOrZero(),
        progressPercent = progressPercent ?: 0.0,
        isExceeded = isExceeded == true,
        currencyCode = currencyCode ?: defaultCurrencyCode ?: "VND",
    )
}

private fun BudgetCategoryDto.toDomain(): BudgetCategory {
    val stableName = name.orEmpty()
    return BudgetCategory(
        id = id.orEmpty(),
        name = stableName,
        displayName = CategoryDisplayNameLocalizer.localize(
            stableName = stableName,
            displayName = displayName,
            iconKey = icon,
            locale = locale,
        ),
        displayDescription = displayDescription.takeIfNotBlank(),
        locale = locale.takeIfNotBlank(),
        icon = icon,
        color = color,
        type = type,
        isSystem = isSystem == true,
    )
}

private fun JsonElement.normalizedObject(): JsonObject {
    val root = takeIf { it.isJsonObject }?.asJsonObject ?: JsonObject()
    return root.objectMember("data")
        ?.objectMember("budget")
        ?: root.objectMember("data")
            ?.objectMember("summary")
        ?: root.objectMember("budget")
        ?: root.objectMember("data")
        ?: root
}

private fun JsonElement.asBudgetResponseDtoOrNull(): BudgetResponseDto? {
    val objectValue = takeIf { it.isJsonObject }?.asJsonObject ?: return null
    return objectValue.asBudgetResponseDtoOrNull()
}

private fun JsonObject.asBudgetResponseDtoOrNull(): BudgetResponseDto? {
    return BudgetResponseDto(
        id = stringMember("id"),
        name = stringMember("name"),
        amount = stringMember("amount"),
        currencyCode = stringMember("currencyCode"),
        period = stringMember("period"),
        startDate = stringMember("startDate"),
        endDate = stringMember("endDate"),
        categoryId = stringMember("categoryId"),
        category = objectMember("category")?.toBudgetCategoryDto(),
        spentAmount = stringMember("spentAmount"),
        remainingAmount = stringMember("remainingAmount"),
        exceededAmount = stringMember("exceededAmount"),
        progressPercent = doubleMember("progressPercent"),
        isExceeded = booleanMember("isExceeded"),
        createdAt = stringMember("createdAt"),
        updatedAt = stringMember("updatedAt"),
        deletedAt = stringMember("deletedAt"),
    )
}

private fun JsonObject.toTotalBudgetSummaryDto(): TotalBudgetSummaryDto {
    return TotalBudgetSummaryDto(
        budgetAmount = stringMember("budgetAmount"),
        spentAmount = stringMember("spentAmount"),
        remainingAmount = stringMember("remainingAmount"),
        exceededAmount = stringMember("exceededAmount"),
        progressPercent = doubleMember("progressPercent"),
        isExceeded = booleanMember("isExceeded"),
        currencyCode = stringMember("currencyCode"),
    )
}

private fun JsonElement.toCategoryBudgetResponseDto(): CategoryBudgetResponseDto? {
    val objectValue = takeIf { it.isJsonObject }?.asJsonObject ?: return null
    return CategoryBudgetResponseDto(
        id = objectValue.stringMember("id"),
        name = objectValue.stringMember("name"),
        displayName = objectValue.stringMember("displayName")
            ?: objectValue.stringMember("categoryDisplayName")
            ?: objectValue.objectMember("category")?.stringMember("displayName"),
        category = objectValue.objectMember("category")?.toBudgetCategoryDto(),
        budgetAmount = objectValue.stringMember("budgetAmount"),
        spentAmount = objectValue.stringMember("spentAmount"),
        remainingAmount = objectValue.stringMember("remainingAmount"),
        exceededAmount = objectValue.stringMember("exceededAmount"),
        progressPercent = objectValue.doubleMember("progressPercent"),
        isExceeded = objectValue.booleanMember("isExceeded"),
        currencyCode = objectValue.stringMember("currencyCode"),
    )
}

private fun JsonObject.toBudgetCategoryDto(): BudgetCategoryDto {
    return BudgetCategoryDto(
        id = stringMember("id"),
        name = stringMember("name"),
        displayName = stringMember("displayName"),
        displayDescription = stringMember("displayDescription"),
        locale = stringMember("locale"),
        icon = stringMember("icon"),
        color = stringMember("color"),
        type = stringMember("type"),
        isSystem = booleanMember("isSystem"),
    )
}

private fun <T> JsonObject.arrayMember(
    name: String,
    mapper: (JsonElement) -> T?,
): List<T> {
    val member = get(name) ?: return emptyList()
    return if (member.isJsonArray) {
        member.asJsonArray.mapNotNull(mapper)
    } else {
        emptyList()
    }
}

private fun JsonObject.objectMember(name: String): JsonObject? {
    val member = get(name) ?: return null
    return member.takeIf { it.isJsonObject }?.asJsonObject
}

private fun JsonObject.stringMember(name: String): String? {
    val member = get(name) ?: return null
    return runCatching { member.asString }.getOrNull()
}

private fun JsonObject.booleanMember(name: String): Boolean? {
    val member = get(name) ?: return null
    return runCatching { member.asBoolean }.getOrNull()
}

private fun JsonObject.doubleMember(name: String): Double? {
    val member = get(name) ?: return null
    return runCatching { member.asDouble }.getOrNull()
}

private fun JsonObject.intMember(name: String): Int? {
    val member = get(name) ?: return null
    return runCatching { member.asInt }.getOrNull()
}

private fun String?.toMoneyOrZero(): BigDecimal {
    return this
        ?.trim()
        ?.takeIf { it.isNotEmpty() }
        ?.let { runCatching { BigDecimal(it) }.getOrNull() }
        ?: BigDecimal.ZERO
}

private fun String?.takeIfNotBlank(): String? {
    return this?.trim()?.takeIf { it.isNotEmpty() }
}
