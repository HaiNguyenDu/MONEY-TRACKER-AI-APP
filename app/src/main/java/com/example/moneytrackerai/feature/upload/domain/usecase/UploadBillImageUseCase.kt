package com.example.moneytrackerai.feature.upload.domain.usecase

import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.feature.upload.domain.model.UploadedFile
import com.example.moneytrackerai.feature.upload.domain.repository.UploadRepository
import javax.inject.Inject

class UploadBillImageUseCase @Inject constructor(
    private val repository: UploadRepository,
) {
    suspend operator fun invoke(uriString: String): AppResult<UploadedFile> {
        return repository.uploadBillImage(uriString)
    }
}
