package com.example.moneytrackerai.core.voice

import android.speech.SpeechRecognizer

enum class VoiceRecognitionError {
    Audio,
    Client,
    InsufficientPermissions,
    Network,
    NetworkTimeout,
    NoMatch,
    RecognizerBusy,
    Server,
    SpeechTimeout,
    RecognitionUnavailable,
    Unknown,
}

fun Int.toVoiceRecognitionError(): VoiceRecognitionError {
    return when (this) {
        SpeechRecognizer.ERROR_AUDIO -> VoiceRecognitionError.Audio
        SpeechRecognizer.ERROR_CLIENT -> VoiceRecognitionError.Client
        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> VoiceRecognitionError.InsufficientPermissions
        SpeechRecognizer.ERROR_NETWORK -> VoiceRecognitionError.Network
        SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> VoiceRecognitionError.NetworkTimeout
        SpeechRecognizer.ERROR_NO_MATCH -> VoiceRecognitionError.NoMatch
        SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> VoiceRecognitionError.RecognizerBusy
        SpeechRecognizer.ERROR_SERVER -> VoiceRecognitionError.Server
        SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> VoiceRecognitionError.SpeechTimeout
        else -> VoiceRecognitionError.Unknown
    }
}
