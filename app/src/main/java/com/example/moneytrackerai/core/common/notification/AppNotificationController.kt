package com.example.moneytrackerai.core.common.notification

import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

@Singleton
class AppNotificationController @Inject constructor() {

    private val _notifications = MutableSharedFlow<AppNotification>(
        extraBufferCapacity = 8,
    )
    val notifications = _notifications.asSharedFlow()

    fun show(notification: AppNotification) {
        _notifications.tryEmit(notification)
    }

    fun showSuccess(
        message: String,
        title: String? = null,
        durationMillis: Long = AppNotification.DefaultDurationMillis,
    ) {
        show(
            AppNotification(
                type = AppNotificationType.Success,
                title = title,
                message = message,
                durationMillis = durationMillis,
            )
        )
    }

    fun showError(
        message: String,
        title: String? = null,
        durationMillis: Long = AppNotification.DefaultDurationMillis,
    ) {
        show(
            AppNotification(
                type = AppNotificationType.Error,
                title = title,
                message = message,
                durationMillis = durationMillis,
            )
        )
    }

    fun showWarning(
        message: String,
        title: String? = null,
        durationMillis: Long = AppNotification.DefaultDurationMillis,
    ) {
        show(
            AppNotification(
                type = AppNotificationType.Warning,
                title = title,
                message = message,
                durationMillis = durationMillis,
            )
        )
    }

    fun showInfo(
        message: String,
        title: String? = null,
        durationMillis: Long = AppNotification.DefaultDurationMillis,
    ) {
        show(
            AppNotification(
                type = AppNotificationType.Info,
                title = title,
                message = message,
                durationMillis = durationMillis,
            )
        )
    }
}
