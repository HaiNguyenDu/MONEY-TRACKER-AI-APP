package com.example.moneytrackerai.shared.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.common.result.AppError

@Composable
fun AppError.localizedMessage(): String {
    return when (this) {
        AppError.Network -> stringResource(R.string.error_network)
        AppError.Timeout -> stringResource(R.string.error_timeout)
        is AppError.Unauthorized -> message.cleanOrNull()
            ?: stringResource(R.string.error_unauthorized)
        is AppError.Forbidden -> message.cleanOrNull()
            ?: stringResource(R.string.error_forbidden)
        is AppError.NotFound -> message.cleanOrNull()
            ?: stringResource(R.string.error_not_found)
        is AppError.Validation -> details.toDisplayMessage()
            ?: message.cleanOrNull()
            ?: stringResource(R.string.error_validation)
        is AppError.Server -> message.cleanOrNull()
            ?: stringResource(R.string.error_server)
        is AppError.Unknown -> stringResource(R.string.error_unknown)
    }
}

private fun List<String>.toDisplayMessage(): String? {
    return mapNotNull { it.cleanOrNull() }
        .takeIf { it.isNotEmpty() }
        ?.joinToString(separator = "\n")
}

private fun String?.cleanOrNull(): String? {
    return this?.trim()?.takeIf { it.isNotEmpty() }
}
