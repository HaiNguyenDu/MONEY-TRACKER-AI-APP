package com.example.moneytrackerai.feature.ai_chat.presentation.voice

import com.example.moneytrackerai.core.voice.VoiceRecognitionError

sealed interface VoiceInputUiState {
    data object Idle : VoiceInputUiState
    data class Listening(val partialText: String = "") : VoiceInputUiState
    data object Processing : VoiceInputUiState
    data class Result(val text: String) : VoiceInputUiState
    data object PermissionDenied : VoiceInputUiState
    data object PermissionPermanentlyDenied : VoiceInputUiState
    data class Error(val error: VoiceRecognitionError, val message: String) : VoiceInputUiState
}

sealed interface VoiceInputEvent {
    data class PermissionSnapshot(
        val granted: Boolean,
        val permanentlyDenied: Boolean,
    ) : VoiceInputEvent

    data object StartListening : VoiceInputEvent
    data object StopListening : VoiceInputEvent
    data object Cancel : VoiceInputEvent
    data object TryAgain : VoiceInputEvent
    data object UseText : VoiceInputEvent
    data object GrantPermission : VoiceInputEvent
    data object OpenSettings : VoiceInputEvent
    data class PermissionResult(
        val granted: Boolean,
        val permanentlyDenied: Boolean,
    ) : VoiceInputEvent

    data object ReadyForSpeech : VoiceInputEvent
    data class SpeechResult(val text: String) : VoiceInputEvent
    data class SpeechPartialResult(val text: String) : VoiceInputEvent
    data class SpeechError(val error: VoiceRecognitionError) : VoiceInputEvent
}

sealed interface VoiceInputEffect {
    data class InsertTextToChatInput(val text: String) : VoiceInputEffect
    data object RequestMicrophonePermission : VoiceInputEffect
    data object OpenAppSettings : VoiceInputEffect
    data object Dismiss : VoiceInputEffect
    data class ShowSnackbar(val message: String) : VoiceInputEffect
}
