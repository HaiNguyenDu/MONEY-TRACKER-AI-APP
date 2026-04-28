package com.example.moneytrackerai.app

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.moneytrackerai.core.designsystem.MtTheme
import com.example.moneytrackerai.core.navigation.AppNavHost

@Composable
fun MoneyTrackerAiApp() {
    MtTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            AppNavHost()
        }
    }
}
