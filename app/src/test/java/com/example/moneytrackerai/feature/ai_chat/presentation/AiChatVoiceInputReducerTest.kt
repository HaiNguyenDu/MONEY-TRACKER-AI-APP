package com.example.moneytrackerai.feature.ai_chat.presentation

import org.junit.Assert.assertEquals
import org.junit.Test

class AiChatVoiceInputReducerTest {

    @Test
    fun `recognized text with empty input sets input`() {
        assertEquals(
            "ăn phở 50k",
            appendVoiceTextToChatInput(currentInput = "", recognizedText = " ăn phở 50k "),
        )
    }

    @Test
    fun `recognized text with existing input appends with one space`() {
        assertEquals(
            "ghi chi tiêu ăn phở 50k",
            appendVoiceTextToChatInput(currentInput = "ghi chi tiêu", recognizedText = "ăn phở 50k"),
        )
    }

    @Test
    fun `blank recognized text leaves input unchanged`() {
        assertEquals(
            "ghi chi tiêu",
            appendVoiceTextToChatInput(currentInput = "ghi chi tiêu", recognizedText = "  "),
        )
    }
}
