package com.example.moneytrackerai.feature.transaction.data.mapper

import com.example.moneytrackerai.feature.transaction.data.remote.dto.TransactionResponseDto
import com.example.moneytrackerai.feature.transaction.domain.model.Transaction
import com.example.moneytrackerai.feature.transaction.domain.model.TransactionType
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import java.math.BigDecimal

fun TransactionResponseDto.toDomain(): Transaction {
    return Transaction(
        id = id.orEmpty(),
        title = title.orEmpty(),
        note = note,
        amount = amount.toMoneyOrZero(),
        currencyCode = currencyCode ?: "VND",
        type = TransactionType.fromKey(type),
        categoryId = categoryId,
        categoryName = categoryName,
        categoryIcon = categoryIcon,
        walletId = walletId,
        walletName = walletName,
        walletType = walletType,
        occurredAt = occurredAt,
        hasLocation = hasLocation == true,
        hasAttachment = hasAttachment == true,
        isExcludedFromReport = isExcludedFromReport == true,
        isAiDetection = isAiDetection == true,
    )
}

fun JsonElement.toTransactionList(): List<TransactionResponseDto> {
    return when {
        isJsonArray -> asJsonArray.mapNotNull { it.asTransactionDtoOrNull() }
        isJsonObject -> {
            val root = asJsonObject
            root.arrayMember("data")
                ?: root.arrayMember("items")
                ?: root.arrayMember("transactions")
                ?: root.objectMember("data")?.arrayMember("items")
                ?: root.objectMember("data")?.arrayMember("transactions")
                ?: emptyList()
        }
        else -> emptyList()
    }
}

private fun JsonElement.asTransactionDtoOrNull(): TransactionResponseDto? {
    val objectValue = takeIf { it.isJsonObject }?.asJsonObject ?: return null
    val category = objectValue.objectMember("category")
    val wallet = objectValue.objectMember("wallet")
    return TransactionResponseDto(
        id = objectValue.stringMember("id"),
        title = objectValue.stringMember("title")
            ?: objectValue.stringMember("name")
            ?: category?.stringMember("name")
            ?: objectValue.stringMember("merchantName"),
        note = objectValue.stringMember("note") ?: objectValue.stringMember("description"),
        amount = objectValue.stringMember("amount")
            ?: objectValue.stringMember("totalAmount")
            ?: objectValue.stringMember("value"),
        currencyCode = objectValue.stringMember("currencyCode") ?: wallet?.stringMember("currencyCode"),
        type = objectValue.stringMember("type") ?: objectValue.stringMember("transactionType"),
        categoryId = objectValue.stringMember("categoryId") ?: category?.stringMember("id"),
        categoryName = objectValue.stringMember("categoryName") ?: category?.stringMember("name"),
        categoryIcon = objectValue.stringMember("categoryIcon") ?: category?.stringMember("icon"),
        walletId = objectValue.stringMember("walletId") ?: wallet?.stringMember("id"),
        walletName = objectValue.stringMember("walletName") ?: wallet?.stringMember("name"),
        walletType = objectValue.stringMember("walletType") ?: wallet?.stringMember("type"),
        occurredAt = objectValue.stringMember("occurredAt")
            ?: objectValue.stringMember("transactionDate")
            ?: objectValue.stringMember("date")
            ?: objectValue.stringMember("createdAt"),
        hasLocation = objectValue.booleanMember("hasLocation")
            ?: objectValue.objectMember("location")?.let { true },
        hasAttachment = objectValue.booleanMember("hasAttachment")
            ?: objectValue.arrayMemberRaw("attachments")?.let { it.size() > 0 },
        isExcludedFromReport = objectValue.booleanMember("isExcludedFromReport")
            ?: objectValue.booleanMember("excludedFromReport"),
        isAiDetection = objectValue.booleanMember("isAiDetection")
            ?: objectValue.booleanMember("isAiDetected"),
    )
}

private fun JsonObject.arrayMember(name: String): List<TransactionResponseDto>? {
    val member = get(name) ?: return null
    return member.takeIf { it.isJsonArray }?.asJsonArray?.mapNotNull { it.asTransactionDtoOrNull() }
}

private fun JsonObject.arrayMemberRaw(name: String) = get(name)?.takeIf { it.isJsonArray }?.asJsonArray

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

private fun String?.toMoneyOrZero(): BigDecimal {
    return this
        ?.trim()
        ?.takeIf { it.isNotEmpty() }
        ?.let { runCatching { BigDecimal(it) }.getOrNull() }
        ?: BigDecimal.ZERO
}
