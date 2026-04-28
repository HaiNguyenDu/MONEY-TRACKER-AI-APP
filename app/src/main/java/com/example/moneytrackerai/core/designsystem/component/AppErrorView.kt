package com.example.moneytrackerai.core.designsystem.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun AppErrorView(
    message: String,
    modifier: Modifier = Modifier,
    onRetry: (() -> Unit)? = null,
) {
    MtErrorState(
        title = "Something went wrong",
        description = message,
        modifier = modifier,
        onActionClick = onRetry,
    )
}
