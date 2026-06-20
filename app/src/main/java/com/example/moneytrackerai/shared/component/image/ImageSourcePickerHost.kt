package com.example.moneytrackerai.shared.component.image

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.example.moneytrackerai.R

@Composable
fun ImageSourcePickerHost(
    visible: Boolean,
    onDismiss: () -> Unit,
    onImageSelected: (Uri) -> Unit,
    onError: (ImageSourcePickerError) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val currentOnImageSelected by rememberUpdatedState(onImageSelected)
    val currentOnError by rememberUpdatedState(onError)
    var pendingCameraUriString by rememberSaveable { mutableStateOf<String?>(null) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        uri?.let(currentOnImageSelected)
    }
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture(),
    ) { captured ->
        val capturedUri = pendingCameraUriString?.let(Uri::parse)
        pendingCameraUriString = null
        if (captured && capturedUri != null) {
            currentOnImageSelected(capturedUri)
        }
    }

    ImageSourceBottomSheet(
        visible = visible,
        title = stringResource(id = R.string.image_source_title),
        subtitle = stringResource(id = R.string.image_source_subtitle),
        galleryTitle = stringResource(id = R.string.image_source_gallery_title),
        gallerySubtitle = stringResource(id = R.string.image_source_gallery_subtitle),
        cameraTitle = stringResource(id = R.string.image_source_camera_title),
        cameraSubtitle = stringResource(id = R.string.image_source_camera_subtitle),
        footerNote = stringResource(id = R.string.image_source_supported_formats),
        closeContentDescription = stringResource(id = R.string.image_source_cancel),
        onDismiss = onDismiss,
        onPickFromGallery = {
            onDismiss()
            runCatching {
                galleryLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                )
            }.onFailure {
                currentOnError(ImageSourcePickerError.GalleryUnavailable)
            }
        },
        onTakePhoto = {
            onDismiss()
            val imageUri = runCatching { context.createTempImageUri() }.getOrNull()
            if (imageUri == null) {
                currentOnError(ImageSourcePickerError.ImageFileCreationFailed)
            } else {
                pendingCameraUriString = imageUri.toString()
                runCatching {
                    cameraLauncher.launch(imageUri)
                }.onFailure {
                    pendingCameraUriString = null
                    currentOnError(ImageSourcePickerError.CameraUnavailable)
                }
            }
        },
        modifier = modifier,
    )
}

enum class ImageSourcePickerError(@StringRes val messageResId: Int) {
    ImageFileCreationFailed(R.string.image_source_error_create_file),
    CameraUnavailable(R.string.image_source_error_camera_unavailable),
    GalleryUnavailable(R.string.image_source_error_gallery_unavailable),
}
