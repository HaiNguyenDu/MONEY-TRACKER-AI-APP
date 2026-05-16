package com.example.moneytrackerai.feature.settings.presentation.language

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moneytrackerai.core.model.AppLanguage
import com.example.moneytrackerai.feature.settings.domain.usecase.SetAppLanguageUseCase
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
class LanguageSelectionViewModel @Inject constructor(
    private val setAppLanguageUseCase: SetAppLanguageUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LanguageSelectionUiState())
    val uiState = _uiState.asStateFlow()

    private val _effect = Channel<LanguageSelectionUiEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    fun onEvent(event: LanguageSelectionUiEvent) {
        when (event) {
            is LanguageSelectionUiEvent.OnLanguageSelected -> {
                _uiState.update {
                    it.copy(
                        selectedLanguage = event.language,
                        errorMessage = null,
                    )
                }
            }
            LanguageSelectionUiEvent.OnContinueClick -> saveLanguage()
            LanguageSelectionUiEvent.OnRetryClick -> saveLanguage()
        }
    }

    private fun saveLanguage() {
        if (_uiState.value.isSaving) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSaving = true,
                    errorMessage = null,
                )
            }
            runCatching {
                setAppLanguageUseCase(_uiState.value.selectedLanguage)
            }.onSuccess {
                _uiState.update { current -> current.copy(isSaving = false) }
                _effect.send(LanguageSelectionUiEffect.ContinueToApp)
            }.onFailure {
                _uiState.update { current ->
                    current.copy(
                        isSaving = false,
                        errorMessage = UiMessage.LanguageSelectionSaveFailed,
                    )
                }
            }
        }
    }
}
