package com.example.moneytrackerai.feature.upload.data.repository

import android.content.ContentResolver
import android.content.Context
import android.database.Cursor
import android.net.Uri
import android.provider.OpenableColumns
import com.example.moneytrackerai.core.common.result.AppError
import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.core.network.safeApiCall
import com.example.moneytrackerai.feature.upload.data.mapper.toUploadedFileOrNull
import com.example.moneytrackerai.feature.upload.data.remote.UploadApi
import com.example.moneytrackerai.feature.upload.domain.model.UploadedFile
import com.example.moneytrackerai.feature.upload.domain.repository.UploadRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import javax.inject.Inject
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import okio.BufferedSink
import okio.source

class UploadRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val uploadApi: UploadApi,
) : UploadRepository {

    override suspend fun uploadBillImage(uriString: String): AppResult<UploadedFile> {
        val uri = runCatching { Uri.parse(uriString) }.getOrNull()
            ?: return AppResult.Error(AppError.Validation(message = "Invalid image URI."))
        val contentResolver = context.contentResolver
        val mimeType = contentResolver.getType(uri)
            ?.takeIf { it.startsWith("image/", ignoreCase = true) }
            ?: return AppResult.Error(AppError.Validation(message = "Unsupported image type."))

        val requestBody = ContentUriRequestBody(
            contentResolver = contentResolver,
            uri = uri,
            mimeType = mimeType,
        )
        val filePart = MultipartBody.Part.createFormData(
            name = "file",
            filename = contentResolver.displayName(uri) ?: "bill-image",
            body = requestBody,
        )
        val purpose = "ai_bill_scan".toRequestBody("text/plain".toMediaType())

        return when (val result = safeApiCall { uploadApi.uploadFile(file = filePart, purpose = purpose) }) {
            is AppResult.Success -> {
                result.data.toUploadedFileOrNull()
                    ?.let { AppResult.Success(it) }
                    ?: AppResult.Error(AppError.Validation(message = "Upload response is missing uploadId."))
            }
            is AppResult.Error -> result
        }
    }
}

private class ContentUriRequestBody(
    private val contentResolver: ContentResolver,
    private val uri: Uri,
    private val mimeType: String,
) : RequestBody() {
    override fun contentType() = mimeType.toMediaType()

    override fun contentLength(): Long {
        return contentResolver.openAssetFileDescriptor(uri, "r")?.use { it.length } ?: -1L
    }

    override fun writeTo(sink: BufferedSink) {
        val input = contentResolver.openInputStream(uri)
            ?: throw IOException("Unable to open selected image.")
        input.use { stream ->
            stream.source().use { source ->
                sink.writeAll(source)
            }
        }
    }
}

private fun ContentResolver.displayName(uri: Uri): String? {
    return query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
        ?.use { cursor: Cursor ->
            if (cursor.moveToFirst()) {
                cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    .takeIf { it >= 0 }
                    ?.let(cursor::getString)
            } else {
                null
            }
        }
        ?.trim()
        ?.takeIf { it.isNotEmpty() }
}
