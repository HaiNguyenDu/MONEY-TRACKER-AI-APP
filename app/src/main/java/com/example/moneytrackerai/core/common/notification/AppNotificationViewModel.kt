package com.example.moneytrackerai.core.common.notification

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class AppNotificationViewModel @Inject constructor(
    private val controller: AppNotificationController,
) : ViewModel() {

    val notifications = controller.notifications

    fun show(notification: AppNotification) {
        controller.show(notification)
    }
}
