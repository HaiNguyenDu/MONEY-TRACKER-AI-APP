package com.example.moneytrackerai.core.voice

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import com.example.moneytrackerai.core.datastore.AppPreferencesDataStore
import com.example.moneytrackerai.core.locale.BackendLocale
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

class AndroidVoiceToTextHelper @Inject constructor(
    @ApplicationContext private val context: Context,
    private val appPreferencesDataStore: AppPreferencesDataStore,
) : VoiceToTextHelper {

    private var speechRecognizer: SpeechRecognizer? = null
    private var activeCallback: VoiceToTextCallback? = null

    override fun isRecognitionAvailable(): Boolean {
        return SpeechRecognizer.isRecognitionAvailable(context)
    }

    override fun startListening(callback: VoiceToTextCallback) {
        activeCallback = callback
        val recognizer = speechRecognizer ?: SpeechRecognizer.createSpeechRecognizer(context).also {
            speechRecognizer = it
        }
        recognizer.setRecognitionListener(createRecognitionListener())
        recognizer.startListening(createRecognizerIntent())
    }

    override fun stopListening() {
        speechRecognizer?.stopListening()
    }

    override fun cancel() {
        speechRecognizer?.cancel()
    }

    override fun destroy() {
        activeCallback = null
        speechRecognizer?.destroy()
        speechRecognizer = null
    }

    private fun createRecognizerIntent(): Intent {
        val languageTag = resolveRecognitionLanguageTag()
        return Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, languageTag)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, languageTag)
            putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, languageTag)
        }
    }

    private fun resolveRecognitionLanguageTag(): String {
        return runBlocking {
            BackendLocale.fromLanguageCode(
                appPreferencesDataStore.observePreferences().first().selectedLanguageCode,
            )
        }
    }

    private fun createRecognitionListener(): RecognitionListener {
        return object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                activeCallback?.onReadyForSpeech()
            }

            override fun onBeginningOfSpeech() = Unit

            override fun onRmsChanged(rmsdB: Float) = Unit

            override fun onBufferReceived(buffer: ByteArray?) = Unit

            override fun onEndOfSpeech() {
                activeCallback?.onEndOfSpeech()
            }

            override fun onError(error: Int) {
                activeCallback?.onError(error.toVoiceRecognitionError())
            }

            override fun onResults(results: Bundle?) {
                activeCallback?.onResult(results.bestMatchText())
            }

            override fun onPartialResults(partialResults: Bundle?) {
                activeCallback?.onPartialResult(partialResults.bestMatchText())
            }

            override fun onEvent(eventType: Int, params: Bundle?) = Unit
        }
    }
}

private fun Bundle?.bestMatchText(): String {
    return this
        ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
        ?.firstOrNull()
        .orEmpty()
        .trim()
}
