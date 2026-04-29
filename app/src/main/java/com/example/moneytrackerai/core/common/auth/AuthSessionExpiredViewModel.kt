package com.example.moneytrackerai.core.common.auth

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class AuthSessionExpiredViewModel @Inject constructor(
    notifier: AuthSessionExpiredNotifier,
) : ViewModel() {

    val events = notifier.events
}
