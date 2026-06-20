package com.example.moneytrackerai.shared.component.image

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

fun Context.createTempImageUri(): Uri {
    val imageFile = File.createTempFile(
        "bill_${System.currentTimeMillis()}_",
        ".jpg",
        cacheDir,
    )
    return FileProvider.getUriForFile(
        this,
        "$packageName.fileprovider",
        imageFile,
    )
}
