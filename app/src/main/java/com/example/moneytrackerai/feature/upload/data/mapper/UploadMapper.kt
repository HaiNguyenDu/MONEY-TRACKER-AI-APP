package com.example.moneytrackerai.feature.upload.data.mapper

import com.example.moneytrackerai.feature.upload.domain.model.UploadedFile
import com.google.gson.JsonElement
import com.google.gson.JsonObject

fun JsonElement.toUploadedFileOrNull(): UploadedFile? {
    val root = takeIf { it.isJsonObject }?.asJsonObject ?: return null
    val payload = root.objectMember("data")?.objectMember("file")
        ?: root.objectMember("data")?.objectMember("upload")
        ?: root.objectMember("data")
        ?: root.objectMember("file")
        ?: root.objectMember("upload")
        ?: root
    val id = payload.stringMember("uploadId")
        ?: payload.stringMember("id")
        ?: payload.stringMember("fileId")
        ?: payload.stringMember("_id")
        ?: return null
    return UploadedFile(
        id = id,
        url = payload.stringMember("url") ?: payload.stringMember("publicUrl"),
        mimeType = payload.stringMember("mimeType") ?: payload.stringMember("contentType"),
        purpose = payload.stringMember("purpose"),
    )
}

private fun JsonObject.objectMember(name: String): JsonObject? {
    return get(name)?.takeIf { it.isJsonObject }?.asJsonObject
}

private fun JsonObject.stringMember(name: String): String? {
    return get(name)
        ?.takeIf { it.isJsonPrimitive }
        ?.asJsonPrimitive
        ?.takeIf { it.isString || it.isNumber }
        ?.asString
        ?.trim()
        ?.takeIf { it.isNotEmpty() }
}
