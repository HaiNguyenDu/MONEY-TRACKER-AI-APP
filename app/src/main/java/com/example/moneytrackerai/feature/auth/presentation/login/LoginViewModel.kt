package com.example.moneytrackerai.feature.auth.presentation.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moneytrackerai.core.common.result.AppError
import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.feature.auth.domain.usecase.LoginUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState = _uiState.asStateFlow()

    private val _effect = Channel<LoginUiEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    fun onEvent(event: LoginUiEvent) {
        when (event) {
            is LoginUiEvent.EmailChanged -> {
                _uiState.update { state ->
                    state.copy(email = event.value, errorMessage = null)
                }
            }

            is LoginUiEvent.PasswordChanged -> {
                _uiState.update { state ->
                    state.copy(password = event.value, errorMessage = null)
                }
            }

            LoginUiEvent.SubmitClicked -> submit()
        }
    }

    private fun submit() {
        val state = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            when (val result = loginUseCase(state.email, state.password)) {
                is AppResult.Success -> _effect.send(LoginUiEffect.NavigateHome)
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(errorMessage = result.error.toMessage())
                    }
                }
            }

            _uiState.update { it.copy(isLoading = false) }
        }
    }

    private fun AppError.toMessage(): String {
        return when (this) {
            AppError.Forbidden -> "You do not have access."
            AppError.Network -> "Check your connection and try again."
            AppError.NotFound -> "The requested resource was not found."
            AppError.Unauthorized -> "Authentication is required."
            is AppError.Server -> message ?: "Server error $code."
            is AppError.Unknown -> throwable?.message ?: "Something went wrong."
            is AppError.Validation -> message ?: "Check the entered information."
        }
    }
}
