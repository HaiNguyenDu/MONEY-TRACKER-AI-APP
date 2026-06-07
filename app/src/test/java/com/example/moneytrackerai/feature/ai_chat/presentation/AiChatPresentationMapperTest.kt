package com.example.moneytrackerai.feature.ai_chat.presentation

import com.example.moneytrackerai.feature.ai_chat.domain.model.AiBudgetDraft
import com.example.moneytrackerai.feature.ai_chat.domain.model.AiChatResponse
import com.example.moneytrackerai.feature.ai_chat.domain.model.AiConversationMessage
import com.example.moneytrackerai.feature.ai_chat.domain.model.AiConversationMessageRole
import com.example.moneytrackerai.feature.ai_chat.domain.model.AiDraftStatus
import com.example.moneytrackerai.feature.ai_chat.domain.model.AiIntent
import com.example.moneytrackerai.feature.ai_chat.domain.model.AiSuggestedOption
import com.example.moneytrackerai.feature.ai_chat.domain.model.AiTransactionDraft
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class AiChatPresentationMapperTest {

    @Test
    fun toUiModel_mapsBudgetDraftAsCardEvenWhenIntentIsUnknown() {
        val response = AiChatResponse(
            conversationId = "conversation-1",
            messageId = "message-1",
            intent = AiIntent.Unknown,
            message = "Draft updated.",
            data = null,
            draftId = null,
            draftTransaction = null,
            draftBudgetId = "budget-draft-1",
            draftBudget = budgetDraft(id = "budget-draft-1"),
            suggestedOptions = emptyList(),
            reportCards = emptyList(),
            requiresConfirmation = false,
            status = AiDraftStatus.Pending,
            draftState = null,
            confidence = null,
            warnings = emptyList(),
            source = null,
            durationMs = null,
        )

        val message = response.toUiModel()

        assertEquals(AiChatMessageUiType.BudgetDraft, message.type)
        assertEquals("budget-draft-1", message.draftId)
        assertNotNull(message.draftBudget)
    }

    @Test
    fun toUiModel_keepsRestoredClarificationPromptAsClarificationWhenIntentIsUnknown() {
        val restored = AiConversationMessage(
            id = "message-clarification",
            role = AiConversationMessageRole.Assistant,
            content = "Which category should I use?",
            imageUrls = emptyList(),
            uploadId = null,
            intent = AiIntent.Unknown,
            draftId = "draft-1",
            draftTransaction = transactionDraft(id = "draft-1"),
            draftBudget = null,
            data = null,
            suggestedOptions = listOf(
                AiSuggestedOption(
                    id = "category-food",
                    name = "Food",
                    type = null,
                    kind = "category",
                ),
            ),
            reportCards = emptyList(),
            requiresConfirmation = false,
            status = AiDraftStatus.Unknown,
            draftState = null,
            confidence = null,
            warnings = emptyList(),
            source = null,
            createdAt = "2026-06-06T09:00:00.000Z",
        )

        val message = restored.toUiModel()

        assertEquals(AiChatMessageUiType.Clarification, message.type)
        assertEquals("Which category should I use?", message.text)
        assertEquals("Food", message.suggestedOptions.single().name)
    }

    @Test
    fun toUiModel_usesTopLevelCoordinatesAsTransactionDraftLocation() {
        val restored = AiConversationMessage(
            id = "message-draft",
            role = AiConversationMessageRole.Assistant,
            content = "Draft created.",
            imageUrls = emptyList(),
            uploadId = null,
            intent = AiIntent.CreateTransactionFromText,
            draftId = "draft-1",
            draftTransaction = transactionDraft(id = "draft-1"),
            draftBudget = null,
            data = null,
            suggestedOptions = emptyList(),
            reportCards = emptyList(),
            requiresConfirmation = true,
            status = AiDraftStatus.Pending,
            draftState = null,
            confidence = null,
            warnings = emptyList(),
            source = "AI_TEXT_EXTRACTED",
            createdAt = "2026-06-06T09:00:00.000Z",
        )

        val message = restored.toUiModel()

        assertEquals(AiChatMessageUiType.TransactionDraftLocation, message.type)
        assertNotNull(message.draftTransaction?.location)
        assertEquals(16.0392, message.draftTransaction?.location?.latitude ?: 0.0, 0.0001)
        assertEquals(108.2275, message.draftTransaction?.location?.longitude ?: 0.0, 0.0001)
    }

    private fun budgetDraft(id: String): AiBudgetDraft {
        return AiBudgetDraft(
            id = id,
            name = "Food budget",
            amount = "1000000",
            spentAmount = "0",
            remainingAmount = "1000000",
            progressPercent = 0.0,
            currencyCode = "VND",
            categoryId = "category-1",
            categoryName = "Food",
            categoryDisplayName = "Food",
            periodType = "monthly",
            startDate = "2026-06-01T00:00:00.000Z",
            endDate = "2026-06-30T23:59:59.999Z",
            displayPeriod = "June 2026",
            confidence = null,
            needsReview = false,
            warnings = emptyList(),
            status = AiDraftStatus.Pending,
            canConfirm = true,
            canReject = true,
            budgetId = null,
        )
    }

    private fun transactionDraft(id: String): AiTransactionDraft {
        return AiTransactionDraft(
            id = id,
            source = "AI_TEXT_EXTRACTED",
            title = "Helio night market",
            merchantName = "Helio night market",
            type = "expense",
            amount = "500000",
            currencyCode = "VND",
            date = "2026-06-06T09:00:00.000Z",
            walletId = null,
            walletName = null,
            categoryId = null,
            categoryName = null,
            categoryDisplayName = null,
            note = null,
            uploadId = null,
            imageUrl = null,
            imageUrls = emptyList(),
            uploadIds = emptyList(),
            items = emptyList(),
            isAiDetection = true,
            needsReview = false,
            confidence = null,
            warnings = emptyList(),
            placeName = "Helio Night Market",
            address = "Duong 2/9, Da Nang",
            latitude = 16.0392,
            longitude = 108.2275,
            location = null,
        )
    }
}
