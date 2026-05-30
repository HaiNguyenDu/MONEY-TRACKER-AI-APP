package com.example.moneytrackerai.feature.report.data.mapper

import com.example.moneytrackerai.feature.report.data.remote.dto.ReportBudgetProgressResponseDto
import com.example.moneytrackerai.feature.report.data.remote.dto.ReportCategoryBudgetDto
import com.example.moneytrackerai.feature.report.data.remote.dto.ReportCategorySummaryDto
import com.example.moneytrackerai.feature.report.data.remote.dto.ReportDatePointDto
import com.example.moneytrackerai.feature.report.data.remote.dto.ReportOverviewResponseDto
import com.example.moneytrackerai.feature.report.data.remote.dto.ReportWalletSummaryDto
import com.example.moneytrackerai.feature.report.domain.model.ReportBudgetProgress
import com.example.moneytrackerai.feature.report.domain.model.ReportCategoryBudget
import com.example.moneytrackerai.feature.report.domain.model.ReportCategorySummary
import com.example.moneytrackerai.feature.report.domain.model.ReportDatePoint
import com.example.moneytrackerai.feature.report.domain.model.ReportOverview
import com.example.moneytrackerai.feature.report.domain.model.ReportWalletSummary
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
            ?: (
                root.stringMember("topExpenseCategoryDisplayName")
                    ?: root.stringMember("topExpenseCategoryName")
                    ?: root.stringMember("topExpenseCategory")
                )?.let { name ->
                ReportCategorySummaryDto(
                    id = null,
                    name = name,
                    displayName = root.stringMember("topExpenseCategoryDisplayName"),
                    icon = null,
                    amount = null,
                    currencyCode = root.stringMember("currencyCode"),
                )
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
        budgetId = root.stringMember("budgetId") ?: totalBudget?.stringMember("budgetId"),
        name = root.stringMember("name") ?: totalBudget?.stringMember("name"),
        spentAmount = root.moneyMember("spentAmount") ?: totalBudget?.moneyMember("spentAmount"),
        budgetAmount = root.moneyMember("budgetAmount") ?: totalBudget?.moneyMember("budgetAmount"),
        remainingAmount = root.moneyMember("remainingAmount") ?: totalBudget?.moneyMember("remainingAmount"),
        exceededAmount = root.moneyMember("exceededAmount") ?: totalBudget?.moneyMember("exceededAmount"),
        progressPercent = root.doubleMember("progressPercent") ?: totalBudget?.doubleMember("progressPercent"),
        isExceeded = root.booleanMember("isExceeded") ?: totalBudget?.booleanMember("isExceeded"),
        warningCount = root.intMember("warningCount"),
        currencyCode = root.stringMember("currencyCode") ?: totalBudget?.stringMember("currencyCode"),
        categoryBudgets = root.arrayMember("categoryBudgets") { it.toCategoryBudgetDtoOrNull() }
            .ifEmpty { root.objectMember("data")?.arrayMember("categoryBudgets") { it.toCategoryBudgetDtoOrNull() }.orEmpty() },
    )
}

fun JsonElement.toReportWalletListDto(): List<ReportWalletSummaryDto> {
    return when {
        isJsonArray -> asJsonArray.mapNotNull { it.toWalletSummaryDtoOrNull() }
        isJsonObject -> {
            val root = asJsonObject
            root.arrayMember("data") { it.toWalletSummaryDtoOrNull() }
                .ifEmpty { root.arrayMember("items") { it.toWalletSummaryDtoOrNull() } }
                .ifEmpty { root.arrayMember("wallets") { it.toWalletSummaryDtoOrNull() } }
                .ifEmpty { root.objectMember("data")?.arrayMember("items") { it.toWalletSummaryDtoOrNull() }.orEmpty() }
                .ifEmpty { root.objectMember("data")?.arrayMember("wallets") { it.toWalletSummaryDtoOrNull() }.orEmpty() }
        }
        else -> emptyList()
    }
}

fun JsonElement.toReportDatePointListDto(): List<ReportDatePointDto> {
    return when {
        isJsonArray -> asJsonArray.mapNotNull { it.toDatePointDtoOrNull() }
        isJsonObject -> {
            val root = asJsonObject
            root.arrayMember("data") { it.toDatePointDtoOrNull() }
                .ifEmpty { root.arrayMember("items") { it.toDatePointDtoOrNull() } }
                .ifEmpty { root.arrayMember("points") { it.toDatePointDtoOrNull() } }
                .ifEmpty { root.objectMember("data")?.arrayMember("items") { it.toDatePointDtoOrNull() }.orEmpty() }
                .ifEmpty { root.objectMember("data")?.arrayMember("points") { it.toDatePointDtoOrNull() }.orEmpty() }
        }
        else -> emptyList()
    }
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
        id = id ?: categoryId,
        name = displayName.takeIfNotBlank() ?: name.orEmpty().ifBlank { "Spending" },
        iconKey = icon,
        color = color,
        type = type,
        amount = amount.toMoneyOrZero(),
        currencyCode = currencyCode ?: defaultCurrencyCode ?: "VND",
        transactionCount = transactionCount ?: 0,
        percent = percent ?: 0.0,
    )
}

fun ReportBudgetProgressResponseDto.toDomain(): ReportBudgetProgress {
    val currency = currencyCode ?: categoryBudgets.firstOrNull()?.currencyCode ?: "VND"
    return ReportBudgetProgress(
        budgetId = budgetId,
        name = name,
        spentAmount = spentAmount.toMoneyOrZero(),
        budgetAmount = budgetAmount.toMoneyOrZero(),
        remainingAmount = remainingAmount.toMoneyOrZero(),
        exceededAmount = exceededAmount.toMoneyOrZero(),
        progressPercent = progressPercent ?: 0.0,
        isExceeded = isExceeded ?: false,
        warningCount = warningCount ?: 0,
        currencyCode = currency,
        categoryBudgets = categoryBudgets.map { it.toDomain(currency) },
    )
}

fun ReportCategoryBudgetDto.toDomain(defaultCurrencyCode: String): ReportCategoryBudget {
    return ReportCategoryBudget(
        budgetId = budgetId,
        categoryId = categoryId,
        categoryName = categoryDisplayName.takeIfNotBlank()
            ?: categoryName.orEmpty().ifBlank { "Category budget" },
        categoryIcon = categoryIcon,
        budgetAmount = budgetAmount.toMoneyOrZero(),
        spentAmount = spentAmount.toMoneyOrZero(),
        remainingAmount = remainingAmount.toMoneyOrZero(),
        exceededAmount = exceededAmount.toMoneyOrZero(),
        progressPercent = progressPercent ?: 0.0,
        isExceeded = isExceeded ?: false,
        currencyCode = currencyCode ?: defaultCurrencyCode,
    )
}

fun ReportWalletSummaryDto.toDomain(): ReportWalletSummary {
    return ReportWalletSummary(
        walletId = walletId,
        walletName = walletName.orEmpty().ifBlank { "Wallet" },
        walletType = walletType,
        walletIcon = walletIcon,
        walletColor = walletColor,
        currencyCode = currencyCode ?: "VND",
        totalIncome = totalIncome.toMoneyOrZero(),
        totalExpense = totalExpense.toMoneyOrZero(),
        netBalance = netBalance.toMoneyOrZero(),
        transactionCount = transactionCount ?: 0,
        percentOfExpense = percentOfExpense ?: 0.0,
    )
}

fun ReportDatePointDto.toDomain(defaultCurrencyCode: String? = null): ReportDatePoint {
    return ReportDatePoint(
        label = label.orEmpty().ifBlank { startDate.orEmpty().ifBlank { "Period" } },
        startDate = startDate,
        endDate = endDate,
        totalIncome = totalIncome.toMoneyOrZero(),
        totalExpense = totalExpense.toMoneyOrZero(),
        netBalance = netBalance.toMoneyOrZero(),
        transactionCount = transactionCount ?: 0,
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
        categoryId = stringMember("categoryId") ?: category?.stringMember("id"),
        name = stringMember("name") ?: stringMember("categoryName") ?: category?.stringMember("name"),
        displayName = stringMember("displayName")
            ?: stringMember("categoryDisplayName")
            ?: category?.stringMember("displayName"),
        icon = stringMember("icon") ?: stringMember("categoryIcon") ?: category?.stringMember("icon"),
        color = stringMember("color") ?: stringMember("categoryColor") ?: category?.stringMember("color"),
        type = stringMember("type") ?: category?.stringMember("type"),
        amount = moneyMember("amount") ?: moneyMember("totalAmount") ?: moneyMember("totalExpense") ?: moneyMember("value"),
        currencyCode = stringMember("currencyCode"),
        transactionCount = intMember("transactionCount"),
        percent = doubleMember("percent") ?: doubleMember("percentage"),
    )
}

private fun JsonElement.toCategoryBudgetDtoOrNull(): ReportCategoryBudgetDto? {
    val objectValue = takeIf { it.isJsonObject }?.asJsonObject ?: return null
    val category = objectValue.objectMember("category")
    return ReportCategoryBudgetDto(
        budgetId = objectValue.stringMember("budgetId") ?: objectValue.stringMember("id"),
        categoryId = objectValue.stringMember("categoryId") ?: category?.stringMember("id"),
        categoryName = objectValue.stringMember("categoryName") ?: objectValue.stringMember("name") ?: category?.stringMember("name"),
        categoryDisplayName = objectValue.stringMember("categoryDisplayName")
            ?: objectValue.stringMember("displayName")
            ?: category?.stringMember("displayName"),
        categoryIcon = objectValue.stringMember("categoryIcon") ?: objectValue.stringMember("icon") ?: category?.stringMember("icon"),
        budgetAmount = objectValue.moneyMember("budgetAmount") ?: objectValue.moneyMember("amount"),
        spentAmount = objectValue.moneyMember("spentAmount"),
        remainingAmount = objectValue.moneyMember("remainingAmount"),
        exceededAmount = objectValue.moneyMember("exceededAmount"),
        progressPercent = objectValue.doubleMember("progressPercent"),
        isExceeded = objectValue.booleanMember("isExceeded"),
        currencyCode = objectValue.stringMember("currencyCode"),
    )
}

private fun JsonElement.toWalletSummaryDtoOrNull(): ReportWalletSummaryDto? {
    val objectValue = takeIf { it.isJsonObject }?.asJsonObject ?: return null
    val wallet = objectValue.objectMember("wallet")
    return ReportWalletSummaryDto(
        walletId = objectValue.stringMember("walletId") ?: objectValue.stringMember("id") ?: wallet?.stringMember("id"),
        walletName = objectValue.stringMember("walletName") ?: objectValue.stringMember("name") ?: wallet?.stringMember("name"),
        walletType = objectValue.stringMember("walletType") ?: objectValue.stringMember("type") ?: wallet?.stringMember("type"),
        walletIcon = objectValue.stringMember("walletIcon") ?: objectValue.stringMember("icon") ?: wallet?.stringMember("icon"),
        walletColor = objectValue.stringMember("walletColor") ?: objectValue.stringMember("color") ?: wallet?.stringMember("color"),
        currencyCode = objectValue.stringMember("currencyCode") ?: wallet?.stringMember("currencyCode"),
        totalIncome = objectValue.moneyMember("totalIncome"),
        totalExpense = objectValue.moneyMember("totalExpense"),
        netBalance = objectValue.moneyMember("netBalance"),
        transactionCount = objectValue.intMember("transactionCount"),
        percentOfExpense = objectValue.doubleMember("percentOfExpense") ?: objectValue.doubleMember("percent"),
    )
}

private fun JsonElement.toDatePointDtoOrNull(): ReportDatePointDto? {
    val objectValue = takeIf { it.isJsonObject }?.asJsonObject ?: return null
    return ReportDatePointDto(
        label = objectValue.stringMember("label"),
        startDate = objectValue.stringMember("startDate"),
        endDate = objectValue.stringMember("endDate"),
        totalIncome = objectValue.moneyMember("totalIncome"),
        totalExpense = objectValue.moneyMember("totalExpense"),
        netBalance = objectValue.moneyMember("netBalance"),
        transactionCount = objectValue.intMember("transactionCount"),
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

private fun JsonObject.booleanMember(name: String): Boolean? {
    val member = get(name) ?: return null
    return runCatching { member.asBoolean }.getOrNull()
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
