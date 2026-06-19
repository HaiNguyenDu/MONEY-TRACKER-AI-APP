package com.example.moneytrackerai.feature.ai_chat.presentation.voice

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moneytrackerai.core.voice.VoiceRecognitionError
import com.example.moneytrackerai.core.voice.VoiceToTextCallback
import com.example.moneytrackerai.core.voice.VoiceToTextHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class VoiceInputViewModel @Inject constructor(
    private val voiceToTextHelper: VoiceToTextHelper,
) : ViewModel() {

    private val _uiState = MutableStateFlow<VoiceInputUiState>(VoiceInputUiState.Idle)
    val uiState = _uiState.asStateFlow()

    private val _effect = Channel<VoiceInputEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    private var hasMicrophonePermission: Boolean = false
    private var isListening: Boolean = false

    fun onEvent(event: VoiceInputEvent) {
        when (event) {
            is VoiceInputEvent.PermissionSnapshot -> applyPermissionSnapshot(event)
            VoiceInputEvent.StartListening -> startListening()
            VoiceInputEvent.StopListening -> stopListening()
            VoiceInputEvent.Cancel -> cancel()
            VoiceInputEvent.TryAgain -> startListening()
            VoiceInputEvent.UseText -> useText()
            VoiceInputEvent.GrantPermission -> sendEffect(VoiceInputEffect.RequestMicrophonePermission)
            VoiceInputEvent.OpenSettings -> sendEffect(VoiceInputEffect.OpenAppSettings)
            is VoiceInputEvent.PermissionResult -> handlePermissionResult(event)
            VoiceInputEvent.ReadyForSpeech -> _uiState.value = VoiceInputUiState.Listening()
            is VoiceInputEvent.SpeechResult -> handleSpeechResult(event.text)
            is VoiceInputEvent.SpeechPartialResult -> handlePartialResult(event.text)
            is VoiceInputEvent.SpeechError -> handleSpeechError(event.error)
        }
    }

    override fun onCleared() {
        voiceToTextHelper.destroy()
        super.onCleared()
    }

    private fun applyPermissionSnapshot(event: VoiceInputEvent.PermissionSnapshot) {
        hasMicrophonePermission = event.granted
        _uiState.value = when {
            event.granted -> VoiceInputUiState.Idle
            event.permanentlyDenied -> VoiceInputUiState.PermissionPermanentlyDenied
            else -> VoiceInputUiState.PermissionDenied
        }
    }

    private fun handlePermissionResult(event: VoiceInputEvent.PermissionResult) {
        hasMicrophonePermission = event.granted
        when {
            event.granted -> startListening()
            event.permanentlyDenied -> _uiState.value = VoiceInputUiState.PermissionPermanentlyDenied
            else -> _uiState.value = VoiceInputUiState.PermissionDenied
        }
    }

    private fun startListening() {
        if (!hasMicrophonePermission) {
            sendEffect(VoiceInputEffect.RequestMicrophonePermission)
            return
        }
        if (!voiceToTextHelper.isRecognitionAvailable()) {
            _uiState.value = VoiceInputUiState.Error(
                error = VoiceRecognitionError.RecognitionUnavailable,
                message = "Speech recognition is not available on this device.",
            )
            return
        }
        isListening = true
        _uiState.value = VoiceInputUiState.Processing
        voiceToTextHelper.cancel()
        voiceToTextHelper.startListening(
            callback = object : VoiceToTextCallback {
                override fun onReadyForSpeech() {
                    onEvent(VoiceInputEvent.ReadyForSpeech)
                }

                override fun onPartialResult(text: String) {
                    onEvent(VoiceInputEvent.SpeechPartialResult(text))
                }

                override fun onResult(text: String) {
                    onEvent(VoiceInputEvent.SpeechResult(text))
                }

                override fun onEndOfSpeech() {
                    if (isListening) {
                        isListening = false
                        _uiState.value = VoiceInputUiState.Processing
                    }
                }

                override fun onError(error: VoiceRecognitionError) {
                    onEvent(VoiceInputEvent.SpeechError(error))
                }
            },
        )
    }

    private fun stopListening() {
        if (!isListening) return
        isListening = false
        _uiState.value = VoiceInputUiState.Processing
        voiceToTextHelper.stopListening()
    }

    private fun cancel() {
        isListening = false
        voiceToTextHelper.cancel()
        _uiState.value = VoiceInputUiState.Idle
        sendEffect(VoiceInputEffect.Dismiss)
    }

    private fun useText() {
        val text = (_uiState.value as? VoiceInputUiState.Result)?.text?.trim().orEmpty()
        if (text.isBlank()) return
        sendEffect(VoiceInputEffect.InsertTextToChatInput(text))
        sendEffect(VoiceInputEffect.Dismiss)
        _uiState.value = VoiceInputUiState.Idle
    }

    private fun handlePartialResult(text: String) {
        val trimmed = text.trim()
        if (trimmed.isBlank()) return
        _uiState.update { current ->
            if (current is VoiceInputUiState.Listening) {
                current.copy(partialText = trimmed)
            } else {
                current
            }
        }
    }

    private fun handleSpeechResult(text: String) {
        isListening = false
        val trimmed = text.trim()
        _uiState.value = if (trimmed.isBlank()) {
            VoiceInputUiState.Error(
                error = VoiceRecognitionError.NoMatch,
                message = VoiceRecognitionError.NoMatch.toDisplayMessage(),
            )
        } else {
            VoiceInputUiState.Result(trimmed)
        }
    }

    private fun handleSpeechError(error: VoiceRecognitionError) {
        isListening = false
        _uiState.value = when (error) {
            VoiceRecognitionError.InsufficientPermissions -> VoiceInputUiState.PermissionDenied
            else -> VoiceInputUiState.Error(error = error, message = error.toDisplayMessage())
        }
    }

    private fun sendEffect(effect: VoiceInputEffect) {
        viewModelScope.launch {
            _effect.send(effect)
        }
    }
}

private fun VoiceRecognitionError.toDisplayMessage(): String {
    return when (this) {
        VoiceRecognitionError.Audio -> "Microphone error. Please try again."
        VoiceRecognitionError.Client -> "Voice input stopped. Please try again."
        VoiceRecognitionError.InsufficientPermissions -> "Microphone permission is needed."
        VoiceRecognitionError.Network,
        VoiceRecognitionError.NetworkTimeout,
            -> "Voice recognition needs network. Please check your connection."
        VoiceRecognitionError.NoMatch -> "Couldn't recognize your voice. Please try again."
        VoiceRecognitionError.RecognizerBusy -> "Voice input is busy. Please try again."
        VoiceRecognitionError.Server -> "Voice recognition service is unavailable. Please try again."
        VoiceRecognitionError.SpeechTimeout -> "Couldn't hear anything. Please try again."
        VoiceRecognitionError.RecognitionUnavailable -> "Speech recognition is not available on this device."
        VoiceRecognitionError.Unknown -> "Couldn't recognize your voice. Please try again."
    }
}
