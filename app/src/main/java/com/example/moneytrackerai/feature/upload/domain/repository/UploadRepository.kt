package com.example.moneytrackerai.feature.upload.domain.repository

import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.feature.upload.domain.model.UploadedFile

interface UploadRepository {
    suspend fun uploadBillImage(uriString: String): AppResult<UploadedFile>
}
