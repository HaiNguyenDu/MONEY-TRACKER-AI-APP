package com.example.moneytrackerai.core.common.auth

import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

@Singleton
class AuthSessionExpiredNotifier @Inject constructor() {

    private val _events = MutableSharedFlow<Unit>(
        extraBufferCapacity = 1,
    )
    val events = _events.asSharedFlow()

    fun notifySessionExpired() {
        _events.tryEmit(Unit)
    }
}
