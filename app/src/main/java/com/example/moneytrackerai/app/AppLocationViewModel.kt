package com.example.moneytrackerai.app

import androidx.lifecycle.ViewModel
import com.example.moneytrackerai.core.location.AppLocationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class AppLocationViewModel @Inject constructor(
    private val appLocationRepository: AppLocationRepository,
) : ViewModel() {

    fun refreshPermissionState() {
        appLocationRepository.refreshFromPermissionState()
    }

    fun onPermissionResult(granted: Boolean) {
        if (granted) {
            appLocationRepository.updateForPermission(granted = true)
        } else {
            appLocationRepository.markPermissionDenied()
        }
    }
}
