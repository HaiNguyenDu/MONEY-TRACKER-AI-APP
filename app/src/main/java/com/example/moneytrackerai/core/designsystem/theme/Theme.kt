package com.example.moneytrackerai.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import com.example.moneytrackerai.core.designsystem.MtTheme

@Composable
fun MoneyTrackerAiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MtTheme(
        darkTheme = darkTheme,
        content = content,
    )
}
