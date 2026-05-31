package com.example.moneytrackerai.core.common.result

import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser

data class ServerErrorDto(
    val statusCode: Int? = null,
    val message: String? = null,
    val error: String? = null,
    val details: List<String> = emptyList(),
    val code: String? = null,
) {
    val displayMessage: String?
        get() = message.cleanOrNull() ?: error.cleanOrNull()
}

fun String?.toServerErrorDto(): ServerErrorDto? {
    val raw = this?.trim().orEmpty()
    if (raw.isBlank()) return null

    return runCatching {
        val root = JsonParser.parseString(raw)
        if (!root.isJsonObject) return@runCatching null

        val jsonObject = root.asJsonObject
        val messageDetails = jsonObject.stringArrayOrEmpty("message")
        val details = jsonObject.stringListOrEmpty("details").ifEmpty { messageDetails }

        ServerErrorDto(
            statusCode = jsonObject.intOrNull("statusCode"),
            message = jsonObject.messageStringOrNull("message"),
            error = jsonObject.stringOrNull("error"),
            details = details,
            code = jsonObject.objectOrNull("details")?.stringOrNull("code")
                ?: jsonObject.stringOrNull("code"),
        )
    }.getOrNull()
}

private fun JsonObject.objectOrNull(name: String): JsonObject? {
    return get(name)?.takeIf { it.isJsonObject }?.asJsonObject
}

private fun JsonObject.intOrNull(name: String): Int? {
    val element = get(name) ?: return null
    return when {
        element.isJsonPrimitive && element.asJsonPrimitive.isNumber -> element.asInt
        element.isJsonPrimitive && element.asJsonPrimitive.isString -> element.asString.toIntOrNull()
        else -> null
    }
}

private fun JsonObject.messageStringOrNull(name: String): String? {
    val element = get(name) ?: return null
    return when {
        element.isJsonPrimitive && element.asJsonPrimitive.isString -> element.asString.cleanOrNull()
        element.isJsonArray -> element.asJsonArray
            .mapNotNull { it.toDisplayString() }
            .joinToString(separator = "\n")
            .cleanOrNull()
        else -> null
    }
}

private fun JsonObject.stringOrNull(name: String): String? {
    val element = get(name) ?: return null
    return if (element.isJsonPrimitive && element.asJsonPrimitive.isString) {
        element.asString.cleanOrNull()
    } else {
        null
    }
}

private fun JsonObject.stringListOrEmpty(name: String): List<String> {
    val element = get(name) ?: return emptyList()
    return when {
        element.isJsonArray -> element.asJsonArray.mapNotNull { it.toDisplayString() }
        else -> listOfNotNull(element.toDisplayString())
    }
}

private fun JsonObject.stringArrayOrEmpty(name: String): List<String> {
    val element = get(name) ?: return emptyList()
    return when {
        element.isJsonArray -> element.asJsonArray.mapNotNull { it.toDisplayString() }
        else -> emptyList()
    }
}

private fun JsonElement.toDisplayString(): String? {
    return when {
        isJsonPrimitive && asJsonPrimitive.isString -> asString.cleanOrNull()
        isJsonPrimitive -> asString.cleanOrNull()
        isJsonObject -> asJsonObject.objectDisplayString()
        else -> null
    }
}

private fun JsonObject.objectDisplayString(): String? {
    val message = messageStringOrNull("message")
        ?: stringOrNull("error")
        ?: stringOrNull("description")
    val field = stringOrNull("field")
        ?: stringOrNull("property")
        ?: stringOrNull("path")

    return when {
        field != null && message != null -> "$field: $message"
        message != null -> message
        else -> null
    }
}

private fun String?.cleanOrNull(): String? {
    return this?.trim()?.takeIf { it.isNotEmpty() }
}
