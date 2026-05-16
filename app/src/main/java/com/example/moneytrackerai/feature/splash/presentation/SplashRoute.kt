package com.example.moneytrackerai.feature.splash.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.moneytrackerai.core.navigation.AppStartUiState
import com.example.moneytrackerai.core.navigation.AppStartViewModel
import kotlinx.coroutines.delay

@Composable
fun SplashRoute(
    onLanguageSelectionRequired: () -> Unit,
    onAuthenticated: () -> Unit,
    onFirstWalletRequired: () -> Unit,
    onUnauthenticated: () -> Unit,
    viewModel: AppStartViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var isMinimumDurationMet by remember { mutableStateOf(false) }
    var hasNavigated by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(MinimumSplashDurationMillis)
        isMinimumDurationMet = true
    }

    LaunchedEffect(uiState, isMinimumDurationMet) {
        if (!isMinimumDurationMet || hasNavigated) {
            return@LaunchedEffect
        }
        when (uiState) {
            AppStartUiState.LanguageSelectionRequired -> {
                hasNavigated = true
                onLanguageSelectionRequired()
            }
            AppStartUiState.Authenticated -> {
                hasNavigated = true
                onAuthenticated()
            }
            AppStartUiState.FirstWalletRequired -> {
                hasNavigated = true
                onFirstWalletRequired()
            }
            AppStartUiState.Unauthenticated -> {
                hasNavigated = true
                onUnauthenticated()
            }
            AppStartUiState.Loading -> Unit
        }
    }

    SplashScreen()
}

private const val MinimumSplashDurationMillis = 2_500L
