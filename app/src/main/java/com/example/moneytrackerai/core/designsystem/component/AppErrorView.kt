package com.example.moneytrackerai.core.designsystem.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.moneytrackerai.R

@Composable
fun AppErrorView(
    message: String,
    modifier: Modifier = Modifier,
    onRetry: (() -> Unit)? = null,
) {
    MtErrorState(
        title = stringResource(R.string.error_unknown_title),
        description = message,
        modifier = modifier,
        onActionClick = onRetry,
    )
}
