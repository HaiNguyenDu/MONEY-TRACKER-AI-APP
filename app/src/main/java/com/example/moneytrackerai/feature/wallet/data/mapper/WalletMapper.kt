package com.example.moneytrackerai.feature.wallet.data.mapper

import com.example.moneytrackerai.feature.wallet.data.remote.dto.WalletListResponseDto
import com.example.moneytrackerai.feature.wallet.data.remote.dto.WalletResponseDto
import com.example.moneytrackerai.feature.wallet.domain.model.Wallet
import com.example.moneytrackerai.feature.wallet.domain.model.WalletType
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import java.math.BigDecimal

fun WalletResponseDto.toDomain(): Wallet {
    return Wallet(
        id = id.orEmpty(),
        name = name.orEmpty(),
        type = WalletType.fromKey(type),
        icon = icon,
        description = description,
        balance = balance.toMoneyOrZero(),
        currencyCode = currencyCode ?: "VND",
        color = color ?: "purple",
        isDefault = isDefault == true,
        isExcludedFromReport = isExcludedFromReport == true,
    )
}

fun JsonElement.toWalletListResponseDto(): WalletListResponseDto {
    val wallets = when {
        isJsonArray -> asJsonArray.mapNotNull { it.asWalletDtoOrNull() }
        isJsonObject -> {
            val root = asJsonObject
            root.arrayMember("data")
                ?: root.arrayMember("items")
                ?: root.arrayMember("wallets")
                ?: root.objectMember("data")?.arrayMember("items")
                ?: root.objectMember("data")?.arrayMember("wallets")
                ?: emptyList()
        }
        else -> emptyList()
    }
    return WalletListResponseDto(wallets = wallets)
}

fun JsonElement.toWalletResponseDto(): WalletResponseDto {
    val walletObject = when {
        isJsonObject -> {
            val root = asJsonObject
            root.objectMember("data")
                ?.objectMember("wallet")
                ?: root.objectMember("wallet")
                ?: root.objectMember("data")
                ?: root
        }
        else -> null
    }
    return walletObject?.asWalletDtoOrNull() ?: WalletResponseDto(
        id = null,
        name = null,
        icon = null,
        description = null,
        balance = null,
        currencyCode = null,
        color = null,
        type = null,
        isDefault = null,
        isExcludedFromReport = null,
        createdAt = null,
        updatedAt = null,
    )
}

private fun JsonElement.asWalletDtoOrNull(): WalletResponseDto? {
    val objectValue = takeIf { it.isJsonObject }?.asJsonObject ?: return null
    return WalletResponseDto(
        id = objectValue.stringMember("id"),
        name = objectValue.stringMember("name"),
        type = objectValue.stringMember("type"),
        icon = objectValue.stringMember("icon"),
        description = objectValue.stringMember("description"),
        balance = objectValue.stringMember("balance"),
        currencyCode = objectValue.stringMember("currencyCode"),
        color = objectValue.stringMember("color"),
        isDefault = objectValue.booleanMember("isDefault"),
        isExcludedFromReport = objectValue.booleanMember("isExcludedFromReport"),
        createdAt = objectValue.stringMember("createdAt"),
        updatedAt = objectValue.stringMember("updatedAt"),
    )
}

private fun JsonObject.arrayMember(name: String): List<WalletResponseDto>? {
    val member = get(name) ?: return null
    return when {
        member.isJsonArray -> member.asJsonArray.mapNotNull { it.asWalletDtoOrNull() }
        else -> null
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

private fun String?.toMoneyOrZero(): BigDecimal {
    return this
        ?.trim()
        ?.takeIf { it.isNotEmpty() }
        ?.let { runCatching { BigDecimal(it) }.getOrNull() }
        ?: BigDecimal.ZERO
}
