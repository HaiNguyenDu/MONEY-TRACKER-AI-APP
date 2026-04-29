package com.example.moneytrackerai.core.common.notification

data class AppNotification(
    val id: Long = System.currentTimeMillis(),
    val type: AppNotificationType,
    val title: String? = null,
    val message: String,
    val durationMillis: Long = DefaultDurationMillis,
    val showLeadingIcon: Boolean = true,
) {
    companion object {
        const val DefaultDurationMillis = 2_500L
    }
}
