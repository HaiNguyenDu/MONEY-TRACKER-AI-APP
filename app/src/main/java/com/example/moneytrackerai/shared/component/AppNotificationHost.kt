package com.example.moneytrackerai.shared.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.moneytrackerai.core.common.notification.AppNotification
import com.example.moneytrackerai.core.designsystem.MtSpacing
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

@Composable
fun AppNotificationHost(
    notifications: Flow<AppNotification>,
    modifier: Modifier = Modifier,
) {
    var currentNotification by remember { mutableStateOf<AppNotification?>(null) }
    var isVisible by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(notifications) {
        notifications.collect { notification ->
            if (isVisible) {
                isVisible = false
                delay(NotificationExitMillis)
            }
            currentNotification = notification
            isVisible = true
        }
    }

    val activeNotification = currentNotification
    LaunchedEffect(activeNotification?.id) {
        val notification = activeNotification ?: return@LaunchedEffect
        delay(notification.durationMillis)
        isVisible = false
        delay(NotificationExitMillis)
        if (currentNotification?.id == notification.id) {
            currentNotification = null
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(
                horizontal = MtSpacing.lg,
                vertical = MtSpacing.sm,
            ),
        contentAlignment = Alignment.TopCenter,
    ) {
        AnimatedVisibility(
            visible = isVisible && activeNotification != null,
            enter = slideInHorizontally(
                animationSpec = tween(durationMillis = NotificationAnimationMillis),
                initialOffsetX = { fullWidth -> fullWidth },
            ) + fadeIn(animationSpec = tween(durationMillis = NotificationAnimationMillis)),
            exit = slideOutHorizontally(
                animationSpec = tween(durationMillis = NotificationAnimationMillis),
                targetOffsetX = { fullWidth -> fullWidth },
            ) + fadeOut(animationSpec = tween(durationMillis = NotificationAnimationMillis)),
        ) {
            activeNotification?.let { notification ->
                AppNotificationBanner(
                    notification = notification,
                    onDismiss = {
                        scope.launch {
                            isVisible = false
                            delay(NotificationExitMillis)
                            if (currentNotification?.id == notification.id) {
                                currentNotification = null
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

private const val NotificationAnimationMillis = 280
private const val NotificationExitMillis = 300L
