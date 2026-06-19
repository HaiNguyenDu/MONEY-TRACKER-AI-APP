package com.example.moneytrackerai.core.voice

import android.speech.SpeechRecognizer
import org.junit.Assert.assertEquals
import org.junit.Test

class VoiceRecognitionErrorTest {

    @Test
    fun `maps speech recognizer error codes`() {
        assertEquals(VoiceRecognitionError.Audio, SpeechRecognizer.ERROR_AUDIO.toVoiceRecognitionError())
        assertEquals(VoiceRecognitionError.Client, SpeechRecognizer.ERROR_CLIENT.toVoiceRecognitionError())
        assertEquals(
            VoiceRecognitionError.InsufficientPermissions,
            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS.toVoiceRecognitionError(),
        )
        assertEquals(VoiceRecognitionError.Network, SpeechRecognizer.ERROR_NETWORK.toVoiceRecognitionError())
        assertEquals(
            VoiceRecognitionError.NetworkTimeout,
            SpeechRecognizer.ERROR_NETWORK_TIMEOUT.toVoiceRecognitionError(),
        )
        assertEquals(VoiceRecognitionError.NoMatch, SpeechRecognizer.ERROR_NO_MATCH.toVoiceRecognitionError())
        assertEquals(
            VoiceRecognitionError.RecognizerBusy,
            SpeechRecognizer.ERROR_RECOGNIZER_BUSY.toVoiceRecognitionError(),
        )
        assertEquals(VoiceRecognitionError.Server, SpeechRecognizer.ERROR_SERVER.toVoiceRecognitionError())
        assertEquals(
            VoiceRecognitionError.SpeechTimeout,
            SpeechRecognizer.ERROR_SPEECH_TIMEOUT.toVoiceRecognitionError(),
        )
        assertEquals(VoiceRecognitionError.Unknown, Int.MIN_VALUE.toVoiceRecognitionError())
    }
}
