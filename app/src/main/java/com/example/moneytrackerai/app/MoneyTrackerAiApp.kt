package com.example.moneytrackerai.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.moneytrackerai.core.common.notification.AppNotificationViewModel
import com.example.moneytrackerai.core.designsystem.MtTheme
import com.example.moneytrackerai.core.navigation.AppNavHost
import com.example.moneytrackerai.shared.component.AppNotificationHost

@Composable
fun MoneyTrackerAiApp(
    notificationViewModel: AppNotificationViewModel = hiltViewModel(),
) {
    MtTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                AppNavHost(
                    onShowNotification = notificationViewModel::show,
                )
                AppNotificationHost(
                    notifications = notificationViewModel.notifications,
                    modifier = Modifier.align(Alignment.TopCenter),
                )
            }
        }
    }
}
