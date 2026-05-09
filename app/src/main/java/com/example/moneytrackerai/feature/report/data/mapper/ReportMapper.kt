package com.example.moneytrackerai.feature.report.data.mapper

import com.example.moneytrackerai.feature.report.data.remote.dto.ReportBudgetProgressResponseDto
import com.example.moneytrackerai.feature.report.data.remote.dto.ReportCategorySummaryDto
import com.example.moneytrackerai.feature.report.data.remote.dto.ReportOverviewResponseDto
import com.example.moneytrackerai.feature.report.domain.model.ReportBudgetProgress
import com.example.moneytrackerai.feature.report.domain.model.ReportCategorySummary
import com.example.moneytrackerai.feature.report.domain.model.ReportOverview
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import java.math.BigDecimal

fun JsonElement.toReportOverviewResponseDto(): ReportOverviewResponseDto {
    val root = normalizedObject()
    return ReportOverviewResponseDto(
        startDate = root.stringMember("startDate"),
        endDate = root.stringMember("endDate"),
        currencyCode = root.stringMember("currencyCode"),
        totalIncome = root.moneyMember("totalIncome"),
        totalExpense = root.moneyMember("totalExpense"),
        netBalance = root.moneyMember("netBalance"),
        transactionCount = root.intMember("transactionCount"),
        incomeTransactionCount = root.intMember("incomeTransactionCount"),
        expenseTransactionCount = root.intMember("expenseTransactionCount"),
        averageDailyExpense = root.moneyMember("averageDailyExpense"),
        topExpenseCategory = root.objectMember("topExpenseCategory")?.toCategorySummaryDto()
            ?: root.stringMember("topExpenseCategory")?.let { name ->
                ReportCategorySummaryDto(id = null, name = name, icon = null, amount = null, currencyCode = root.stringMember("currencyCode"))
            },
    )
}

fun JsonElement.toReportCategoryListDto(): List<ReportCategorySummaryDto> {
    return when {
        isJsonArray -> asJsonArray.mapNotNull { it.toCategorySummaryDtoOrNull() }
        isJsonObject -> {
            val root = asJsonObject
            root.arrayMember("data") { it.toCategorySummaryDtoOrNull() }
                .ifEmpty { root.arrayMember("items") { it.toCategorySummaryDtoOrNull() } }
                .ifEmpty { root.arrayMember("categories") { it.toCategorySummaryDtoOrNull() } }
                .ifEmpty { root.objectMember("data")?.arrayMember("items") { it.toCategorySummaryDtoOrNull() }.orEmpty() }
                .ifEmpty { root.objectMember("data")?.arrayMember("categories") { it.toCategorySummaryDtoOrNull() }.orEmpty() }
        }
        else -> emptyList()
    }
}

fun JsonElement.toReportBudgetProgressResponseDto(): ReportBudgetProgressResponseDto {
    val root = normalizedObject()
    val totalBudget = root.objectMember("totalBudget")
    return ReportBudgetProgressResponseDto(
        spentAmount = root.moneyMember("spentAmount") ?: totalBudget?.moneyMember("spentAmount"),
        budgetAmount = root.moneyMember("budgetAmount") ?: totalBudget?.moneyMember("budgetAmount"),
        remainingAmount = root.moneyMember("remainingAmount") ?: totalBudget?.moneyMember("remainingAmount"),
        progressPercent = root.doubleMember("progressPercent") ?: totalBudget?.doubleMember("progressPercent"),
        warningCount = root.intMember("warningCount"),
        currencyCode = root.stringMember("currencyCode") ?: totalBudget?.stringMember("currencyCode"),
    )
}

fun ReportOverviewResponseDto.toDomain(): ReportOverview {
    val currency = currencyCode ?: topExpenseCategory?.currencyCode ?: "VND"
    return ReportOverview(
        startDate = startDate,
        endDate = endDate,
        currencyCode = currency,
        totalIncome = totalIncome.toMoneyOrZero(),
        totalExpense = totalExpense.toMoneyOrZero(),
        netBalance = netBalance.toMoneyOrZero(),
        transactionCount = transactionCount ?: 0,
        incomeTransactionCount = incomeTransactionCount ?: 0,
        expenseTransactionCount = expenseTransactionCount ?: 0,
        averageDailyExpense = averageDailyExpense.toMoneyOrZero(),
        topExpenseCategory = topExpenseCategory?.toDomain(defaultCurrencyCode = currency),
    )
}

fun ReportCategorySummaryDto.toDomain(defaultCurrencyCode: String? = null): ReportCategorySummary {
    return ReportCategorySummary(
        id = id,
        name = name.orEmpty().ifBlank { "Spending" },
        iconKey = icon,
        amount = amount.toMoneyOrZero(),
        currencyCode = currencyCode ?: defaultCurrencyCode ?: "VND",
    )
}

fun ReportBudgetProgressResponseDto.toDomain(): ReportBudgetProgress {
    return ReportBudgetProgress(
        spentAmount = spentAmount.toMoneyOrZero(),
        budgetAmount = budgetAmount.toMoneyOrZero(),
        remainingAmount = remainingAmount.toMoneyOrZero(),
        progressPercent = progressPercent ?: 0.0,
        warningCount = warningCount ?: 0,
        currencyCode = currencyCode ?: "VND",
    )
}

private fun JsonElement.normalizedObject(): JsonObject {
    val root = takeIf { it.isJsonObject }?.asJsonObject ?: JsonObject()
    return root.objectMember("data")
        ?.objectMember("overview")
        ?: root.objectMember("data")
            ?.objectMember("summary")
        ?: root.objectMember("overview")
        ?: root.objectMember("summary")
        ?: root.objectMember("data")
        ?: root
}

private fun JsonElement.toCategorySummaryDtoOrNull(): ReportCategorySummaryDto? {
    val objectValue = takeIf { it.isJsonObject }?.asJsonObject ?: return null
    return objectValue.toCategorySummaryDto()
}

private fun JsonObject.toCategorySummaryDto(): ReportCategorySummaryDto {
    val category = objectMember("category")
    return ReportCategorySummaryDto(
        id = stringMember("id") ?: stringMember("categoryId") ?: category?.stringMember("id"),
        name = stringMember("name") ?: stringMember("categoryName") ?: category?.stringMember("name"),
        icon = stringMember("icon") ?: stringMember("categoryIcon") ?: category?.stringMember("icon"),
        amount = moneyMember("amount") ?: moneyMember("totalAmount") ?: moneyMember("totalExpense") ?: moneyMember("value"),
        currencyCode = stringMember("currencyCode"),
    )
}

private fun <T> JsonObject.arrayMember(
    name: String,
    mapper: (JsonElement) -> T?,
): List<T> {
    val member = get(name) ?: return emptyList()
    return if (member.isJsonArray) member.asJsonArray.mapNotNull(mapper) else emptyList()
}

private fun JsonObject.objectMember(name: String): JsonObject? {
    val member = get(name) ?: return null
    return member.takeIf { it.isJsonObject }?.asJsonObject
}

private fun JsonObject.stringMember(name: String): String? {
    val member = get(name) ?: return null
    return runCatching { member.asString }.getOrNull()
}

private fun JsonObject.moneyMember(name: String): String? {
    return stringMember(name)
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
