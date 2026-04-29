package com.example.moneytrackerai.feature.auth.presentation.signup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.feature.auth.domain.usecase.RegisterUseCase
import com.example.moneytrackerai.feature.wallet.domain.usecase.HasWalletsUseCase
import com.example.moneytrackerai.shared.component.UiMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class SignUpViewModel @Inject constructor(
    private val registerUseCase: RegisterUseCase,
    private val hasWalletsUseCase: HasWalletsUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SignUpUiState())
    val uiState = _uiState.asStateFlow()

    private val _effect = Channel<SignUpUiEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    fun onEvent(event: SignUpUiEvent) {
        when (event) {
            is SignUpUiEvent.FullNameChanged -> {
                _uiState.update {
                    it.copy(fullName = event.value, fullNameError = null, generalError = null)
                }
            }

            is SignUpUiEvent.EmailChanged -> {
                _uiState.update {
                    it.copy(email = event.value, emailError = null, generalError = null)
                }
            }

            is SignUpUiEvent.PasswordChanged -> {
                _uiState.update {
                    it.copy(
                        password = event.value,
                        passwordError = null,
                        confirmPasswordError = null,
                        generalError = null,
                    )
                }
            }

            is SignUpUiEvent.ConfirmPasswordChanged -> {
                _uiState.update {
                    it.copy(
                        confirmPassword = event.value,
                        confirmPasswordError = null,
                        generalError = null,
                    )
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
            SignUpUiEvent.GoogleAuthClicked -> sendMessage(UiMessage.AuthGoogleSignUpLater)
            SignUpUiEvent.SignInClicked -> sendEffect(SignUpUiEffect.NavigateToSignIn)
        }
    }

    private fun submit() {
        val state = _uiState.value
        if (state.isLoading) return
        val fullNameError = if (state.fullName.isBlank()) UiMessage.AuthFullNameRequired else null
        val emailError = if (state.email.isBlank()) UiMessage.AuthEmailRequired else null
        val passwordError = if (state.password.isBlank()) UiMessage.AuthPasswordRequired else null
        val confirmPasswordError = when {
            state.confirmPassword.isBlank() -> null
            state.confirmPassword != state.password -> UiMessage.AuthPasswordsDoNotMatch
            else -> null
        }

        if (
            fullNameError != null ||
            emailError != null ||
            passwordError != null ||
            confirmPasswordError != null
        ) {
            _uiState.update {
                it.copy(
                    fullNameError = fullNameError,
                    emailError = emailError,
                    passwordError = passwordError,
                    confirmPasswordError = confirmPasswordError,
                    generalError = null,
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, generalError = null) }

            when (
                val result = registerUseCase(
                    fullName = state.fullName,
                    email = state.email,
                    password = state.password,
                    confirmPassword = state.confirmPassword.takeIf { it.isNotBlank() },
                )
            ) {
                is AppResult.Success -> navigateAfterAuthSuccess()
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(generalError = result.error)
                    }
                }
            }

            _uiState.update { it.copy(isLoading = false) }
        }
    }

    private suspend fun navigateAfterAuthSuccess() {
        when (val result = hasWalletsUseCase()) {
            is AppResult.Success -> {
                _effect.send(
                    if (result.data) {
                        SignUpUiEffect.NavigateHome
                    } else {
                        SignUpUiEffect.NavigateFirstWalletSetup
                    }
                )
            }
            is AppResult.Error -> _effect.send(SignUpUiEffect.NavigateHome)
        }
    }

    private fun sendMessage(message: UiMessage) {
        sendEffect(SignUpUiEffect.ShowMessage(message))
    }

    private fun sendEffect(effect: SignUpUiEffect) {
        viewModelScope.launch {
            _effect.send(effect)
        }
    }
}
