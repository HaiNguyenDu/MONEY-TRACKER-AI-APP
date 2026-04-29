package com.example.moneytrackerai.feature.auth.presentation.signin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.feature.auth.domain.usecase.LoginUseCase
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
class SignInViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val hasWalletsUseCase: HasWalletsUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SignInUiState())
    val uiState = _uiState.asStateFlow()

    private val _effect = Channel<SignInUiEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    fun onEvent(event: SignInUiEvent) {
        when (event) {
            is SignInUiEvent.EmailChanged -> {
                _uiState.update {
                    it.copy(email = event.value, emailError = null, generalError = null)
                }
            }

            is SignInUiEvent.PasswordChanged -> {
                _uiState.update {
                    it.copy(password = event.value, passwordError = null, generalError = null)
                }
            }

            SignInUiEvent.TogglePasswordVisibility -> {
                _uiState.update {
                    it.copy(isPasswordVisible = !it.isPasswordVisible)
                }
            }

            SignInUiEvent.SubmitClicked -> submit()
            SignInUiEvent.GoogleAuthClicked -> sendMessage(UiMessage.AuthGoogleSignInLater)
            SignInUiEvent.ForgotPasswordClicked -> sendEffect(SignInUiEffect.NavigateForgotPassword)
            SignInUiEvent.SignUpClicked -> sendEffect(SignInUiEffect.NavigateToSignUp)
        }
    }

    private fun submit() {
        val state = _uiState.value
        if (state.isLoading) return

        val emailError = if (state.email.isBlank()) UiMessage.AuthEmailRequired else null
        val passwordError = if (state.password.isBlank()) UiMessage.AuthPasswordRequired else null

        if (emailError != null || passwordError != null) {
            _uiState.update {
                it.copy(
                    emailError = emailError,
                    passwordError = passwordError,
                    generalError = null,
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, generalError = null) }

            when (val result = loginUseCase(state.email, state.password)) {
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
                        SignInUiEffect.NavigateHome
                    } else {
                        SignInUiEffect.NavigateFirstWalletSetup
                    }
                )
            }
            is AppResult.Error -> _effect.send(SignInUiEffect.NavigateHome)
        }
    }

    private fun sendMessage(message: UiMessage) {
        sendEffect(SignInUiEffect.ShowMessage(message))
    }

    private fun sendEffect(effect: SignInUiEffect) {
        viewModelScope.launch {
            _effect.send(effect)
        }
    }
}
