package com.example.moneytrackerai.feature.location.data.mapper

import com.example.moneytrackerai.core.common.result.AppError
import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.feature.location.data.remote.dto.PlaceSuggestionDto
import com.example.moneytrackerai.feature.location.data.remote.dto.ResolvedPlaceDto
import com.example.moneytrackerai.feature.location.domain.model.PlaceSuggestion
import com.example.moneytrackerai.feature.location.domain.model.TransactionLocation
import com.example.moneytrackerai.feature.location.domain.model.TransactionLocationSource
import com.google.gson.JsonElement
import com.google.gson.JsonObject

fun JsonElement.toPlaceSuggestions(): List<PlaceSuggestion> {
    val root = takeIf { it.isJsonObject }?.asJsonObject
    val array = when {
        isJsonArray -> asJsonArray
        root != null -> root.arrayMember("data")
            ?: root.arrayMember("items")
            ?: root.arrayMember("suggestions")
            ?: root.arrayMember("places")
            ?: root.objectMember("data")?.arrayMember("items")
            ?: root.objectMember("data")?.arrayMember("suggestions")
            ?: root.objectMember("data")?.arrayMember("places")
        else -> null
    } ?: return emptyList()

    return array.mapNotNull { element ->
        element.takeIf { it.isJsonObject }
            ?.asJsonObject
            ?.toPlaceSuggestionDto()
            ?.toDomain()
    }
}

fun JsonElement.toTransactionLocationResult(): AppResult<TransactionLocation> {
    val root = takeIf { it.isJsonObject }?.asJsonObject ?: return AppResult.Error(AppError.NotFound())
    val payload = root.objectMember("data")?.objectMember("place")
        ?: root.objectMember("data")?.objectMember("result")
        ?: root.objectMember("data")
        ?: root.objectMember("place")
        ?: root.objectMember("result")
        ?: root
    val dto = payload.toResolvedPlaceDto()
    val latitude = dto.latitude ?: dto.lat
    val longitude = dto.longitude ?: dto.lng
    if (!isValidCoordinate(latitude, longitude)) {
        return AppResult.Error(
            AppError.Validation(
                code = "INVALID_PLACE_COORDINATES",
                message = "Selected place has invalid coordinates.",
            )
        )
    }
    return AppResult.Success(
        TransactionLocation(
            latitude = latitude!!,
            longitude = longitude!!,
            placeName = dto.placeName.takeIfNotBlank() ?: dto.name.takeIfNotBlank(),
            address = dto.address.takeIfNotBlank(),
            externalPlaceId = dto.externalPlaceId.takeIfNotBlank() ?: dto.placeId.takeIfNotBlank(),
            provider = dto.provider.takeIfNotBlank(),
            source = TransactionLocationSource.MANUAL_SEARCH,
        )
    )
}

private fun PlaceSuggestionDto.toDomain(): PlaceSuggestion? {
    val resolvedPlaceId = placeId.takeIfNotBlank() ?: id.takeIfNotBlank() ?: return null
    val resolvedName = placeName.takeIfNotBlank() ?: name.takeIfNotBlank()
    val resolvedDescription = description.takeIfNotBlank()
        ?: address.takeIfNotBlank()
        ?: resolvedName
        ?: return null
    return PlaceSuggestion(
        placeId = resolvedPlaceId,
        name = resolvedName,
        address = address.takeIfNotBlank() ?: resolvedDescription,
        description = resolvedDescription,
        provider = provider.takeIfNotBlank() ?: "places",
    )
}

private fun JsonObject.toPlaceSuggestionDto(): PlaceSuggestionDto {
    return PlaceSuggestionDto(
        placeId = stringMember("placeId") ?: stringMember("externalPlaceId"),
        id = stringMember("id"),
        name = stringMember("name"),
        placeName = stringMember("placeName") ?: stringMember("title"),
        address = stringMember("address") ?: stringMember("formattedAddress"),
        description = stringMember("description") ?: stringMember("subtitle"),
        provider = stringMember("provider"),
    )
}

private fun JsonObject.toResolvedPlaceDto(): ResolvedPlaceDto {
    val location = objectMember("location") ?: objectMember("geometry")
    return ResolvedPlaceDto(
        placeId = stringMember("placeId"),
        externalPlaceId = stringMember("externalPlaceId") ?: stringMember("id"),
        name = stringMember("name"),
        placeName = stringMember("placeName") ?: stringMember("title"),
        address = stringMember("address") ?: stringMember("formattedAddress") ?: stringMember("description"),
        latitude = doubleMember("latitude") ?: location?.doubleMember("latitude"),
        longitude = doubleMember("longitude") ?: location?.doubleMember("longitude"),
        lat = doubleMember("lat") ?: location?.doubleMember("lat"),
        lng = doubleMember("lng") ?: location?.doubleMember("lng"),
        provider = stringMember("provider"),
    )
}

private fun isValidCoordinate(latitude: Double?, longitude: Double?): Boolean {
    return latitude != null &&
        longitude != null &&
        latitude in -90.0..90.0 &&
        longitude in -180.0..180.0
}

private fun JsonObject.objectMember(name: String): JsonObject? {
    return get(name)?.takeIf { it.isJsonObject }?.asJsonObject
}

private fun JsonObject.arrayMember(name: String) = get(name)?.takeIf { it.isJsonArray }?.asJsonArray

private fun JsonObject.stringMember(name: String): String? {
    return get(name)?.let { member -> runCatching { member.asString }.getOrNull() }
}

private fun JsonObject.doubleMember(name: String): Double? {
    return get(name)?.let { member -> runCatching { member.asDouble }.getOrNull() }
}

private fun String?.takeIfNotBlank(): String? {
    return this?.trim()?.takeIf { it.isNotEmpty() }
}
