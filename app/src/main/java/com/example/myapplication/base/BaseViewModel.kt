package com.example.myapplication.base

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onStart

open class BaseViewModel() : ViewModel() {
    private val _isLoading = MutableStateFlow(false)
    internal val isLoading: StateFlow<Boolean> get() = _isLoading

    fun showLoading() {
        _isLoading.value = true
    }

    fun hideLoading() {
        _isLoading.value = false
    }

    override fun onCleared() {
        super.onCleared()
    }

    protected suspend inline infix fun <T> Flow<T>.async(
        crossinline action: suspend (T) -> Unit,
    ) {
        this.onStart { showLoading() }
            .onCompletion { hideLoading() }
            .catch {}
            .collect { action.invoke(it) }
    }
}
