package com.example.moneytrackerai.feature.ai_chat.presentation.voice

import com.example.moneytrackerai.MainDispatcherRule
import com.example.moneytrackerai.core.voice.VoiceRecognitionError
import com.example.moneytrackerai.core.voice.VoiceToTextCallback
import com.example.moneytrackerai.core.voice.VoiceToTextHelper
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class VoiceInputViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `initial state is Idle`() {
        val viewModel = VoiceInputViewModel(FakeVoiceToTextHelper())

        assertEquals(VoiceInputUiState.Idle, viewModel.uiState.value)
    }

    @Test
    fun `StartListening without permission emits RequestMicrophonePermission`() = runTest {
        val viewModel = VoiceInputViewModel(FakeVoiceToTextHelper())
        val effect = async { viewModel.effect.first() }

        viewModel.onEvent(VoiceInputEvent.StartListening)

        assertEquals(VoiceInputEffect.RequestMicrophonePermission, effect.await())
    }

    @Test
    fun `Permission granted starts listening`() {
        val helper = FakeVoiceToTextHelper()
        val viewModel = VoiceInputViewModel(helper)

        viewModel.onEvent(VoiceInputEvent.PermissionResult(granted = true, permanentlyDenied = false))

        assertEquals(1, helper.startListeningCount)
        assertEquals(VoiceInputUiState.Processing, viewModel.uiState.value)
    }

    @Test
    fun `Permission denied shows PermissionDenied`() {
        val viewModel = VoiceInputViewModel(FakeVoiceToTextHelper())

        viewModel.onEvent(VoiceInputEvent.PermissionResult(granted = false, permanentlyDenied = false))

        assertEquals(VoiceInputUiState.PermissionDenied, viewModel.uiState.value)
    }

    @Test
    fun `Permanently denied shows PermissionPermanentlyDenied`() {
        val viewModel = VoiceInputViewModel(FakeVoiceToTextHelper())

        viewModel.onEvent(VoiceInputEvent.PermissionResult(granted = false, permanentlyDenied = true))

        assertEquals(VoiceInputUiState.PermissionPermanentlyDenied, viewModel.uiState.value)
    }

    @Test
    fun `SpeechResult moves to Result state`() {
        val viewModel = VoiceInputViewModel(FakeVoiceToTextHelper())

        viewModel.onEvent(VoiceInputEvent.SpeechResult("ăn phở 50k"))

        assertEquals(VoiceInputUiState.Result("ăn phở 50k"), viewModel.uiState.value)
    }

    @Test
    fun `UseText emits insert text effect`() = runTest {
        val viewModel = VoiceInputViewModel(FakeVoiceToTextHelper())
        viewModel.onEvent(VoiceInputEvent.SpeechResult("ăn phở 50k"))
        val effects = async { viewModel.effect.take(2).toList() }

        viewModel.onEvent(VoiceInputEvent.UseText)

        assertEquals(
            listOf(
                VoiceInputEffect.InsertTextToChatInput("ăn phở 50k"),
                VoiceInputEffect.Dismiss,
            ),
            effects.await(),
        )
    }

    @Test
    fun `Cancel emits Dismiss and cancels listening`() = runTest {
        val helper = FakeVoiceToTextHelper()
        val viewModel = VoiceInputViewModel(helper)
        viewModel.onEvent(VoiceInputEvent.PermissionSnapshot(granted = true, permanentlyDenied = false))
        viewModel.onEvent(VoiceInputEvent.StartListening)
        val effect = async { viewModel.effect.first() }

        viewModel.onEvent(VoiceInputEvent.Cancel)

        assertEquals(VoiceInputEffect.Dismiss, effect.await())
        assertEquals(2, helper.cancelCount)
    }

    @Test
    fun `SpeechError no match shows Error state`() {
        val viewModel = VoiceInputViewModel(FakeVoiceToTextHelper())

        viewModel.onEvent(VoiceInputEvent.SpeechError(VoiceRecognitionError.NoMatch))

        assertTrue(viewModel.uiState.value is VoiceInputUiState.Error)
        assertEquals(
            VoiceRecognitionError.NoMatch,
            (viewModel.uiState.value as VoiceInputUiState.Error).error,
        )
    }

    @Test
    fun `TryAgain from Error starts listening again`() {
        val helper = FakeVoiceToTextHelper()
        val viewModel = VoiceInputViewModel(helper)
        viewModel.onEvent(VoiceInputEvent.PermissionSnapshot(granted = true, permanentlyDenied = false))
        viewModel.onEvent(VoiceInputEvent.StartListening)
        viewModel.onEvent(VoiceInputEvent.SpeechError(VoiceRecognitionError.NoMatch))

        viewModel.onEvent(VoiceInputEvent.TryAgain)

        assertEquals(2, helper.startListeningCount)
    }

    private class FakeVoiceToTextHelper : VoiceToTextHelper {
        var startListeningCount = 0
        var cancelCount = 0
        var callback: VoiceToTextCallback? = null

        override fun isRecognitionAvailable(): Boolean = true

        override fun startListening(callback: VoiceToTextCallback) {
            startListeningCount += 1
            this.callback = callback
        }

        override fun stopListening() = Unit

        override fun cancel() {
            cancelCount += 1
        }

        override fun destroy() = Unit
    }
}
