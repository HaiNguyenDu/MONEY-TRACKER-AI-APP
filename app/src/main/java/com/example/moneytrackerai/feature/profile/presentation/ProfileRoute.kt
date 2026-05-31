package com.example.moneytrackerai.feature.profile.presentation

import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.common.notification.AppNotification
import com.example.moneytrackerai.core.common.notification.AppNotificationType

@Composable
fun ProfileRoute(
    onNavigateToWallets: () -> Unit,
    onNavigateToAuth: () -> Unit,
    onLanguageApplied: () -> Unit,
    onShowNotification: (AppNotification) -> Unit,
    viewModel: ProfileViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val infoTitle = stringResource(id = R.string.notification_info_title)
    val successTitle = stringResource(id = R.string.notification_success_title)

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                ProfileUiEffect.NavigateToWallets -> onNavigateToWallets()
                ProfileUiEffect.NavigateToEditProfile -> Unit
                ProfileUiEffect.NavigateToAuth -> onNavigateToAuth()
                is ProfileUiEffect.OpenUrl -> {
                    runCatching {
                        context.startActivity(
                            Intent(Intent.ACTION_VIEW, Uri.parse(effect.url)).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                        )
                    }
                }
                is ProfileUiEffect.ShowMessage -> {
                    val isLanguageApplied =
                        effect.message == com.example.moneytrackerai.shared.component.UiMessage.ProfileLanguageApplied
                    onShowNotification(
                        AppNotification(
                            type = if (effect.message == com.example.moneytrackerai.shared.component.UiMessage.ProfileCacheCleared ||
                                isLanguageApplied
                            ) {
                                AppNotificationType.Success
                            } else {
                                AppNotificationType.Info
                            },
                            title = if (effect.message == com.example.moneytrackerai.shared.component.UiMessage.ProfileCacheCleared ||
                                effect.message == com.example.moneytrackerai.shared.component.UiMessage.ProfileLanguageApplied
                            ) {
                                successTitle
                            } else {
                                infoTitle
                            },
                            message = context.getString(effect.message.stringResId),
                        )
                    )
                    if (isLanguageApplied) {
                        onLanguageApplied()
                    }
                }
            }
        }
    }

    ProfileScreen(
        uiState = uiState,
        onEvent = viewModel::onEvent,
    )
}
