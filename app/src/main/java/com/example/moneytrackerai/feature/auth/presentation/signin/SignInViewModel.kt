package com.example.moneytrackerai.feature.auth.presentation.signin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class SignInViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(SignInUiState())
    val uiState = _uiState.asStateFlow()

    private val _effect = Channel<SignInUiEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    fun onEvent(event: SignInUiEvent) {
        when (event) {
            is SignInUiEvent.EmailChanged -> {
                _uiState.update {
                    it.copy(email = event.value, emailError = null)
                }
            }

            is SignInUiEvent.PasswordChanged -> {
                _uiState.update {
                    it.copy(password = event.value, passwordError = null)
                }
            }

            SignInUiEvent.TogglePasswordVisibility -> {
                _uiState.update {
                    it.copy(isPasswordVisible = !it.isPasswordVisible)
                }
            }

            SignInUiEvent.SubmitClicked -> submit()
            SignInUiEvent.GoogleAuthClicked -> sendMessage("Google sign in will be connected later.")
            SignInUiEvent.ForgotPasswordClicked -> sendEffect(SignInUiEffect.NavigateForgotPassword)
            SignInUiEvent.SignUpClicked -> sendEffect(SignInUiEffect.NavigateToSignUp)
        }
    }

    private fun submit() {
        val state = _uiState.value
        val emailError = if (state.email.isBlank()) "Email is required." else null
        val passwordError = if (state.password.isBlank()) "Password is required." else null

        if (emailError != null || passwordError != null) {
            _uiState.update {
                it.copy(
                    emailError = emailError,
                    passwordError = passwordError,
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            delay(350)
            _uiState.update { it.copy(isLoading = false) }
            _effect.send(SignInUiEffect.NavigateHome)
        }
    }

    private fun sendMessage(message: String) {
        sendEffect(SignInUiEffect.ShowMessage(message))
    }

    private fun sendEffect(effect: SignInUiEffect) {
        viewModelScope.launch {
            _effect.send(effect)
        }
    }
}
