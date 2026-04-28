package com.example.moneytrackerai.feature.auth.presentation.signup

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
class SignUpViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(SignUpUiState())
    val uiState = _uiState.asStateFlow()

    private val _effect = Channel<SignUpUiEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    fun onEvent(event: SignUpUiEvent) {
        when (event) {
            is SignUpUiEvent.FullNameChanged -> {
                _uiState.update { it.copy(fullName = event.value, fullNameError = null) }
            }

            is SignUpUiEvent.EmailChanged -> {
                _uiState.update { it.copy(email = event.value, emailError = null) }
            }

            is SignUpUiEvent.PasswordChanged -> {
                _uiState.update {
                    it.copy(
                        password = event.value,
                        passwordError = null,
                        confirmPasswordError = null,
                    )
                }
            }

            is SignUpUiEvent.ConfirmPasswordChanged -> {
                _uiState.update {
                    it.copy(confirmPassword = event.value, confirmPasswordError = null)
                }
            }

            SignUpUiEvent.TogglePasswordVisibility -> {
                _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
            }

            SignUpUiEvent.ToggleConfirmPasswordVisibility -> {
                _uiState.update {
                    it.copy(isConfirmPasswordVisible = !it.isConfirmPasswordVisible)
                }
            }

            SignUpUiEvent.SubmitClicked -> submit()
            SignUpUiEvent.GoogleAuthClicked -> sendMessage("Google sign up will be connected later.")
            SignUpUiEvent.SignInClicked -> sendEffect(SignUpUiEffect.NavigateToSignIn)
        }
    }

    private fun submit() {
        val state = _uiState.value
        val fullNameError = if (state.fullName.isBlank()) "Full name is required." else null
        val emailError = if (state.email.isBlank()) "Email is required." else null
        val passwordError = if (state.password.isBlank()) "Password is required." else null

        if (
            fullNameError != null ||
            emailError != null ||
            passwordError != null
        ) {
            _uiState.update {
                it.copy(
                    fullNameError = fullNameError,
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
            _effect.send(SignUpUiEffect.NavigateHome)
        }
    }

    private fun sendMessage(message: String) {
        sendEffect(SignUpUiEffect.ShowMessage(message))
    }

    private fun sendEffect(effect: SignUpUiEffect) {
        viewModelScope.launch {
            _effect.send(effect)
        }
    }
}
