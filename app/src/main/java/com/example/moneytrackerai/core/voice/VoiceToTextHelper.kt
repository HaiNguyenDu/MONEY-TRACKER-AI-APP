package com.example.moneytrackerai.core.voice

interface VoiceToTextCallback {
    fun onReadyForSpeech()
    fun onPartialResult(text: String)
    fun onResult(text: String)
    fun onEndOfSpeech()
    fun onError(error: VoiceRecognitionError)
}

interface VoiceToTextHelper {
    fun isRecognitionAvailable(): Boolean
    fun startListening(callback: VoiceToTextCallback)
    fun stopListening()
    fun cancel()
    fun destroy()
}
