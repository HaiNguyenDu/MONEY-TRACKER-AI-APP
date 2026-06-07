package com.example.moneytrackerai.feature.ai_chat.data.mapper

import com.example.moneytrackerai.feature.ai_chat.domain.model.AiDraftStatus
import com.example.moneytrackerai.feature.ai_chat.domain.model.AiIntent
import com.google.gson.JsonParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AiMapperTest {

    @Test
    fun `chat response maps transaction draft with number amount`() {
        val json = JsonParser.parseString(
            """
            {
              "conversationId": "conversation-1",
              "messageId": "message-1",
              "intent": "create_transaction_from_text",
              "message": "Draft created.",
              "draftId": "draft-1",
              "draftTransaction": {
                "title": "Food",
                "type": "expense",
                "amount": 120000,
                "currencyCode": "VND",
                "category": { "id": "category-1", "name": "Food" },
                "wallet": { "id": "wallet-1", "name": "Cash" },
                "items": [
                  { "name": "Mua cá", "amount": 500000 },
                  { "name": "Mua thịt", "amount": "1000000" },
                  { "name": "Rau" }
                ]
              },
              "requiresConfirmation": true,
              "warnings": null
            }
            """.trimIndent()
        )

        val result = json.toAiChatResponse()

        assertEquals("conversation-1", result.conversationId)
        assertEquals("message-1", result.messageId)
        assertEquals(AiIntent.CreateTransactionFromText, result.intent)
        assertEquals("draft-1", result.draftId)
        assertEquals(true, result.requiresConfirmation)
        assertEquals(AiDraftStatus.Pending, result.status)
        assertTrue(result.warnings.isEmpty())
        assertNotNull(result.draftTransaction)
        assertEquals("120000", result.draftTransaction?.amount)
        assertEquals("wallet-1", result.draftTransaction?.walletId)
        assertEquals("Food", result.draftTransaction?.categoryName)
        assertEquals(3, result.draftTransaction?.items?.size)
        assertEquals("Mua cá", result.draftTransaction?.items?.get(0)?.name)
        assertEquals("500000", result.draftTransaction?.items?.get(0)?.amount)
        assertEquals("1000000", result.draftTransaction?.items?.get(1)?.amount)
        assertNull(result.draftTransaction?.items?.get(2)?.amount)
    }

    @Test
    fun `chat response maps draft id from metadata`() {
        val json = JsonParser.parseString(
            """
            {
              "data": {
                "intent": "create_transaction_from_text",
                "message": "Draft created.",
                "metadata": {
                  "draftId": "metadata-draft-1"
                },
                "transactionDraft": {
                  "name": "Market",
                  "transactionType": "expense",
                  "totalAmount": "30000"
                }
              }
            }
            """.trimIndent()
        )

        val result = json.toAiChatResponse()

        assertEquals("metadata-draft-1", result.draftId)
        assertEquals("30000", result.draftTransaction?.amount)
        assertEquals("Market", result.draftTransaction?.title)
    }

    @Test
    fun `unknown intent maps to unknown and missing draft stays null`() {
        val json = JsonParser.parseString(
            """
            {
              "intent": "new_backend_intent",
              "message": "Plain response"
            }
            """.trimIndent()
        )

        val result = json.toAiChatResponse()

        assertEquals(AiIntent.Unknown, result.intent)
        assertEquals("Plain response", result.message)
        assertNull(result.draftTransaction)
    }

    @Test
    fun `confirm response extracts transaction id from transaction object`() {
        val json = JsonParser.parseString(
            """
            {
              "message": "Transaction created successfully.",
              "draftId": "draft-1",
              "transaction": {
                "id": "transaction-1"
              }
            }
            """.trimIndent()
        )

        val result = json.toConfirmAiDraftResult()

        assertEquals("Transaction created successfully.", result.message)
        assertEquals("draft-1", result.draftId)
        assertEquals("transaction-1", result.transactionId)
    }

    @Test
    fun `chat response maps budget draft with flexible id fields`() {
        val json = JsonParser.parseString(
            """
            {
              "conversationId": "conversation-1",
              "messageId": "message-1",
              "intent": "create_budget_from_text",
              "message": "Budget draft created.",
              "budgetDraftId": "budget-draft-1",
              "budgetDraft": {
                "name": "Food June",
                "amount": 2000000,
                "spentAmount": 450000,
                "progressPercent": 22.5,
                "currencyCode": "VND",
                "category": { "id": "category-1", "name": "Food & Drinks" },
                "periodType": "monthly",
                "startDate": "2026-06-01T00:00:00.000Z",
                "endDate": "2026-06-30T23:59:59.999Z",
                "needsReview": true
              },
              "requiresConfirmation": true
            }
            """.trimIndent()
        )

        val result = json.toAiChatResponse()

        assertEquals(AiIntent.CreateBudgetFromText, result.intent)
        assertEquals("budget-draft-1", result.draftId)
        assertEquals("budget-draft-1", result.draftBudgetId)
        assertNotNull(result.draftBudget)
        assertEquals("Food June", result.draftBudget?.name)
        assertEquals("2000000", result.draftBudget?.amount)
        assertEquals("450000", result.draftBudget?.spentAmount)
        assertEquals(22.5, result.draftBudget?.progressPercent ?: 0.0, 0.01)
        assertEquals("Food & Drinks", result.draftBudget?.categoryName)
        assertEquals(AiDraftStatus.Pending, result.draftState?.status)
        assertEquals(true, result.draftState?.canConfirm)
    }

    @Test
    fun `chat response calculates budget progress from spent and amount when percent missing`() {
        val json = JsonParser.parseString(
            """
            {
              "intent": "create_budget_from_text",
              "message": "Budget draft created.",
              "draftBudgetId": "budget-draft-1",
              "draftBudget": {
                "name": "Coffee",
                "amount": "500000",
                "usedAmount": "125000",
                "currencyCode": "VND"
              },
              "requiresConfirmation": true
            }
            """.trimIndent()
        )

        val result = json.toAiChatResponse()

        assertEquals("125000", result.draftBudget?.spentAmount)
        assertEquals("375000", result.draftBudget?.remainingAmount)
        assertEquals(25.0, result.draftBudget?.progressPercent ?: 0.0, 0.01)
    }

    @Test
    fun `confirm budget response extracts budget id from budget object`() {
        val json = JsonParser.parseString(
            """
            {
              "message": "Budget created successfully.",
              "draftId": "budget-draft-1",
              "budget": {
                "id": "budget-1"
              }
            }
            """.trimIndent()
        )

        val result = json.toConfirmAiBudgetDraftResult()

        assertEquals("Budget created successfully.", result.message)
        assertEquals("budget-draft-1", result.draftId)
        assertEquals("budget-1", result.budgetId)
    }

    @Test
    fun `clarification response maps suggested options from data`() {
        val json = JsonParser.parseString(
            """
            {
              "conversationId": "conversation-1",
              "messageId": "message-1",
              "intent": "clarification",
              "message": "Choose a category.",
              "data": {
                "suggestedOptions": [
                  { "id": "category-1", "name": "Shopping", "kind": "category" },
                  { "id": "category-2", "name": "Food & Drinks", "kind": "category" }
                ]
              }
            }
            """.trimIndent()
        )

        val result = json.toAiChatResponse()

        assertEquals(AiIntent.Clarification, result.intent)
        assertEquals(2, result.suggestedOptions.size)
        assertEquals("Shopping", result.suggestedOptions.first().name)
        assertEquals("category", result.suggestedOptions.first().kind)
    }

    @Test
    fun `chat clarification draft does not create handled draft state`() {
        val json = JsonParser.parseString(
            """
            {
              "conversationId": "conversation-1",
              "messageId": "message-clarification",
              "intent": "clarification",
              "message": "Choose a category.",
              "draftTransaction": {
                "draftId": "draft-1",
                "title": "Market",
                "type": "expense",
                "amount": "150000",
                "items": [
                  { "name": "Coffee", "amount": "50000" },
                  { "name": "Bread", "amount": "100000" }
                ]
              },
              "requiresConfirmation": false,
              "data": {
                "kind": "pending_clarification",
                "pendingAction": {
                  "type": "complete_transaction_draft",
                  "draftId": "draft-1",
                  "missingFields": ["categoryId"]
                },
                "suggestedOptions": [
                  { "id": "category-1", "name": "Shopping", "kind": "category" }
                ]
              }
            }
            """.trimIndent()
        )

        val result = json.toAiChatResponse()

        assertEquals(AiIntent.Clarification, result.intent)
        assertEquals("draft-1", result.draftId)
        assertEquals(AiDraftStatus.Unknown, result.status)
        assertNull(result.draftState)
        assertEquals(2, result.draftTransaction?.items?.size)
        assertEquals("Shopping", result.suggestedOptions.single().name)
    }

    @Test
    fun `chat response completes pending category draft with nested draft id`() {
        val json = JsonParser.parseString(
            """
            {
              "conversationId": "conversation-1",
              "messageId": "message-draft",
              "intent": "create_transaction_from_text",
              "message": "Draft is ready.",
              "draftTransaction": {
                "draftId": "draft-1",
                "title": "Market",
                "type": "expense",
                "amount": "150000",
                "category": { "id": "category-1", "name": "Shopping" },
                "items": [
                  { "name": "Coffee", "amount": "50000", "categoryId": "category-1" },
                  { "name": "Bread", "amount": "100000", "categoryId": "category-1" }
                ]
              },
              "requiresConfirmation": true
            }
            """.trimIndent()
        )

        val result = json.toAiChatResponse()

        assertEquals(AiIntent.CreateTransactionFromText, result.intent)
        assertEquals("draft-1", result.draftId)
        assertEquals(AiDraftStatus.Pending, result.status)
        assertEquals(AiDraftStatus.Pending, result.draftState?.status)
        assertEquals(true, result.draftState?.canConfirm)
        assertEquals(true, result.draftState?.canReject)
        assertEquals("Shopping", result.draftTransaction?.categoryName)
        assertEquals("category-1", result.draftTransaction?.items?.first()?.categoryId)
    }

    @Test
    fun `history maps assistant metadata draft and options safely`() {
        val json = JsonParser.parseString(
            """
            {
              "conversation": { "id": "conversation-1", "type": "ai_chat" },
              "messages": [
                {
                  "id": "message-1",
                  "role": "assistant",
                  "content": "Choose a wallet.",
                  "metadata": {
                    "intent": "clarification",
                    "data": {
                      "options": ["Cash", "Main Wallet"]
                    }
                  }
                },
                {
                  "id": "message-2",
                  "role": "assistant",
                  "content": "Draft created.",
                  "metadata": {
                    "intent": "scan_bill",
                    "draftId": "draft-1",
                    "source": "cache",
                    "draftTransaction": {
                      "merchantName": "Cafe",
                      "totalAmount": "45000",
                      "imageUrls": null,
                      "items": null
                    }
                  }
                }
              ]
            }
            """.trimIndent()
        )

        val result = json.toAiConversationHistory()

        assertEquals("conversation-1", result.conversation?.id)
        assertEquals(2, result.messages.size)
        assertEquals(AiIntent.Clarification, result.messages.first().intent)
        assertEquals("Cash", result.messages.first().suggestedOptions.first().name)
        assertEquals(AiIntent.ScanBill, result.messages.last().intent)
        assertEquals("draft-1", result.messages.last().draftId)
        assertTrue(result.messages.last().draftTransaction?.imageUrls.orEmpty().isEmpty())
        assertTrue(result.messages.last().draftTransaction?.items.orEmpty().isEmpty())
    }

    @Test
    fun `history maps user bill image urls and upload id`() {
        val json = JsonParser.parseString(
            """
            {
              "conversation": { "id": "conversation-1", "type": "ai_chat" },
              "messages": [
                {
                  "id": "message-image",
                  "role": "user",
                  "content": null,
                  "imageUrls": ["https://example.com/receipt.jpg"],
                  "metadata": {
                    "intent": "scan_bill",
                    "uploadId": "upload-1"
                  }
                }
              ]
            }
            """.trimIndent()
        )

        val result = json.toAiConversationHistory()
        val message = result.messages.single()

        assertEquals("upload-1", message.uploadId)
        assertEquals("https://example.com/receipt.jpg", message.imageUrls.single())
    }

    @Test
    fun `history maps budget draft from metadata`() {
        val json = JsonParser.parseString(
            """
            {
              "conversation": { "id": "conversation-1", "type": "ai_chat" },
              "messages": [
                {
                  "id": "message-budget",
                  "role": "assistant",
                  "content": "Budget draft created.",
                  "metadata": {
                    "intent": "create_budget_from_text",
                    "draftBudgetId": "budget-draft-1",
                    "requiresConfirmation": true,
                    "draftBudget": {
                      "name": "Shopping",
                      "amount": "1000000",
                      "categoryName": "Shopping",
                      "periodType": "monthly"
                    }
                  },
                  "draftState": null
                }
              ]
            }
            """.trimIndent()
        )

        val result = json.toAiConversationHistory()
        val message = result.messages.single()

        assertEquals(AiIntent.CreateBudgetFromText, message.intent)
        assertEquals("budget-draft-1", message.draftId)
        assertEquals("Shopping", message.draftBudget?.name)
        assertEquals(AiDraftStatus.Pending, message.draftState?.status)
    }

    @Test
    fun `history maps handled draft statuses from metadata`() {
        val json = JsonParser.parseString(
            """
            {
              "conversation": { "id": "conversation-1", "type": "ai_chat" },
              "messages": [
                {
                  "id": "message-confirmed",
                  "role": "assistant",
                  "content": "Draft saved.",
                  "metadata": {
                    "intent": "create_transaction_from_text",
                    "draftId": "draft-confirmed",
                    "requiresConfirmation": false,
                    "status": "CONFIRMED",
                    "draftTransaction": {
                      "title": "Coffee",
                      "amount": "45000"
                    }
                  }
                },
                {
                  "id": "message-rejected",
                  "role": "assistant",
                  "content": "Draft rejected.",
                  "metadata": {
                    "intent": "scan_bill",
                    "draftId": "draft-rejected",
                    "draftStatus": "REJECTED",
                    "draftTransaction": {
                      "merchantName": "Store",
                      "totalAmount": "90000"
                    }
                  }
                }
              ]
            }
            """.trimIndent()
        )

        val result = json.toAiConversationHistory()

        assertEquals(AiDraftStatus.Confirmed, result.messages.first().status)
        assertEquals(AiDraftStatus.Rejected, result.messages.last().status)
    }

    @Test
    fun `history draft state overrides stale requires confirmation`() {
        val json = JsonParser.parseString(
            """
            {
              "conversation": { "id": "conversation-1", "type": "ai_chat" },
              "messages": [
                {
                  "id": "message-confirmed",
                  "role": "assistant",
                  "content": "Draft created.",
                  "metadata": {
                    "intent": "create_transaction_from_text",
                    "draftId": "draft-1",
                    "requiresConfirmation": true,
                    "draftTransaction": {
                      "title": "Market",
                      "amount": "30000"
                    }
                  },
                  "draftState": {
                    "draftId": "draft-1",
                    "status": "CONFIRMED",
                    "transactionId": "transaction-1",
                    "canConfirm": false,
                    "canReject": false
                  }
                }
              ]
            }
            """.trimIndent()
        )

        val result = json.toAiConversationHistory()
        val message = result.messages.single()

        assertEquals(AiDraftStatus.Confirmed, message.status)
        assertEquals(AiDraftStatus.Confirmed, message.draftState?.status)
        assertEquals("transaction-1", message.draftState?.transactionId)
        assertEquals(false, message.draftState?.canConfirm)
        assertEquals(false, message.draftState?.canReject)
    }

    @Test
    fun `history null draft state with only draft id does not create active pending state`() {
        val json = JsonParser.parseString(
            """
            {
              "conversation": { "id": "conversation-1", "type": "ai_chat" },
              "messages": [
                {
                  "id": "message-safe-null",
                  "role": "assistant",
                  "content": "Draft created.",
                  "metadata": {
                    "intent": "create_transaction_from_text",
                    "draftId": "draft-1",
                    "requiresConfirmation": true
                  },
                  "draftState": null
                }
              ]
            }
            """.trimIndent()
        )

        val result = json.toAiConversationHistory()
        val message = result.messages.single()

        assertEquals(AiDraftStatus.Unknown, message.status)
        assertNull(message.draftState)
    }

    @Test
    fun `history null draft state with confirmable draft transaction falls back to pending`() {
        val json = JsonParser.parseString(
            """
            {
              "conversation": { "id": "conversation-1", "type": "ai_chat" },
              "messages": [
                {
                  "id": "message-pending",
                  "role": "assistant",
                  "content": "Please review before saving.",
                  "metadata": {
                    "intent": "create_transaction_from_text",
                    "draftId": "draft-1",
                    "requiresConfirmation": true,
                    "draftTransaction": {
                      "title": "Market",
                      "amount": "30000"
                    }
                  },
                  "draftState": null
                }
              ]
            }
            """.trimIndent()
        )

        val result = json.toAiConversationHistory()
        val message = result.messages.single()

        assertEquals(AiDraftStatus.Pending, message.status)
        assertEquals(AiDraftStatus.Pending, message.draftState?.status)
        assertEquals(true, message.draftState?.canConfirm)
        assertEquals(true, message.draftState?.canReject)
    }

    @Test
    fun `history clarification draft without confirmation does not become confirmed`() {
        val json = JsonParser.parseString(
            """
            {
              "conversation": { "id": "conversation-1", "type": "ai_chat" },
              "messages": [
                {
                  "id": "message-clarification",
                  "role": "assistant",
                  "content": "Bạn muốn ghi khoản chi này vào danh mục nào?",
                  "metadata": {
                    "intent": "clarification",
                    "draftId": "draft-1",
                    "requiresConfirmation": false,
                    "draftTransaction": {
                      "title": "Market",
                      "amount": "30000"
                    }
                  },
                  "draftState": null
                }
              ]
            }
            """.trimIndent()
        )

        val result = json.toAiConversationHistory()
        val message = result.messages.single()

        assertEquals(AiDraftStatus.Unknown, message.status)
        assertNull(message.draftState)
    }

    @Test
    fun `history infers clarification from pending options when intent is missing`() {
        val json = JsonParser.parseString(
            """
            {
              "conversation": { "id": "conversation-1", "type": "ai_chat" },
              "messages": [
                {
                  "id": "message-clarification",
                  "role": "assistant",
                  "content": "Which category should I use?",
                  "metadata": {
                    "draftId": "draft-1",
                    "requiresConfirmation": false,
                    "draftTransaction": {
                      "draftId": "draft-1",
                      "title": "Helio night market",
                      "amount": "500000"
                    },
                    "data": {
                      "kind": "pending_clarification",
                      "pendingAction": {
                        "type": "complete_transaction_draft",
                        "draftId": "draft-1",
                        "missingFields": ["categoryId"]
                      },
                      "suggestedOptions": [
                        { "id": "category-food", "name": "Food", "kind": "category" }
                      ]
                    }
                  },
                  "draftState": null
                }
              ]
            }
            """.trimIndent()
        )

        val result = json.toAiConversationHistory()
        val message = result.messages.single()

        assertEquals(AiIntent.Clarification, message.intent)
        assertEquals(AiDraftStatus.Unknown, message.status)
        assertNull(message.draftState)
        assertEquals("Food", message.suggestedOptions.single().name)
    }

    @Test
    fun `history infers handled draft status from assistant content`() {
        val json = JsonParser.parseString(
            """
            {
              "conversation": { "id": "conversation-1", "type": "ai_chat" },
              "messages": [
                {
                  "id": "message-confirmed",
                  "role": "assistant",
                  "content": "AI draft confirmed and transaction created.",
                  "metadata": {
                    "intent": "create_transaction_from_text",
                    "draftId": "draft-confirmed"
                  }
                },
                {
                  "id": "message-rejected",
                  "role": "assistant",
                  "content": "Đã từ chối nháp AI.",
                  "metadata": {
                    "intent": "scan_bill",
                    "draftId": "draft-rejected"
                  }
                }
              ]
            }
            """.trimIndent()
        )

        val result = json.toAiConversationHistory()

        assertEquals(AiDraftStatus.Confirmed, result.messages.first().status)
        assertEquals(AiDraftStatus.Rejected, result.messages.last().status)
    }

    @Test
    fun `scan bill chat response maps transaction draft and draft state`() {
        val json = JsonParser.parseString(
            """
            {
              "conversationId": "conversation-1",
              "messageId": "message-scan",
              "intent": "scan_bill",
              "message": "Receipt draft ready.",
              "draftId": "draft-scan-1",
              "draftTransaction": {
                "id": "draft-scan-1",
                "merchantName": "Cafe",
                "totalAmount": "85000",
                "currencyCode": "VND",
                "transactionDate": "2026-05-30T10:00:00.000Z",
                "uploadId": "upload-1",
                "imageUrl": "https://example.com/bill.jpg",
                "confidence": 0.92,
                "warnings": ["Check total"],
                "items": [
                  { "name": "Coffee", "amount": "45000" },
                  { "name": "Cake", "amount": "40000" }
                ]
              },
              "draftState": {
                "draftId": "draft-scan-1",
                "status": "PENDING",
                "canConfirm": true,
                "canReject": true
              }
            }
            """.trimIndent()
        )

        val result = json.toAiChatResponse()

        assertEquals(AiIntent.ScanBill, result.intent)
        assertEquals("draft-scan-1", result.draftId)
        assertEquals("Cafe", result.draftTransaction?.title)
        assertEquals("85000", result.draftTransaction?.amount)
        assertEquals("upload-1", result.draftTransaction?.uploadId)
        assertEquals("https://example.com/bill.jpg", result.draftTransaction?.imageUrl)
        assertEquals(0.92, result.draftTransaction?.confidence ?: 0.0, 0.01)
        assertEquals("Check total", result.draftTransaction?.warnings?.single())
        assertEquals(2, result.draftTransaction?.items?.size)
        assertEquals(AiDraftStatus.Pending, result.draftState?.status)
        assertEquals(true, result.draftState?.canConfirm)
    }

    @Test
    fun `chat response backend draft state overrides requires confirmation`() {
        val json = JsonParser.parseString(
            """
            {
              "intent": "scan_bill",
              "message": "Already confirmed.",
              "draftId": "draft-1",
              "requiresConfirmation": true,
              "draftTransaction": {
                "title": "Market",
                "amount": "30000"
              },
              "draftState": {
                "draftId": "draft-1",
                "status": "CONFIRMED",
                "transactionId": "transaction-1",
                "canConfirm": false,
                "canReject": false
              }
            }
            """.trimIndent()
        )

        val result = json.toAiChatResponse()

        assertEquals(AiDraftStatus.Confirmed, result.draftState?.status)
        assertEquals("transaction-1", result.draftState?.transactionId)
        assertEquals(false, result.draftState?.canConfirm)
        assertEquals(false, result.draftState?.canReject)
    }

    @Test
    fun `scan bill missing category wallet date and location map safely`() {
        val json = JsonParser.parseString(
            """
            {
              "intent": "scan_bill",
              "draftId": "draft-safe",
              "draftTransaction": {
                "title": "Unknown receipt",
                "amount": "120000",
                "warnings": null,
                "location": null
              }
            }
            """.trimIndent()
        )

        val result = json.toAiChatResponse()
        val draft = result.draftTransaction

        assertNotNull(draft)
        assertNull(draft?.walletId)
        assertNull(draft?.categoryId)
        assertNull(draft?.date)
        assertNull(draft?.location)
        assertTrue(draft?.warnings.orEmpty().isEmpty())
    }

    @Test
    fun `chat response maps transaction draft location from lat lng fields`() {
        val json = JsonParser.parseString(
            """
            {
              "intent": "create_transaction_from_text",
              "draftId": "draft-location",
              "draftTransaction": {
                "draftId": "draft-location",
                "title": "Helio night market",
                "type": "expense",
                "amount": "500000",
                "location": {
                  "name": "Helio Night Market",
                  "address": "Duong 2/9, Da Nang",
                  "lat": 16.0392,
                  "lng": 108.2275,
                  "source": "AI_TEXT_EXTRACTED"
                }
              },
              "requiresConfirmation": true
            }
            """.trimIndent()
        )

        val result = json.toAiChatResponse()
        val location = result.draftTransaction?.location

        assertNotNull(location)
        assertEquals("Helio Night Market", location?.placeName)
        assertEquals(16.0392, location?.latitude ?: 0.0, 0.0001)
        assertEquals(108.2275, location?.longitude ?: 0.0, 0.0001)
    }

    @Test
    fun `chat response builds fallback location from top level coordinates`() {
        val json = JsonParser.parseString(
            """
            {
              "intent": "create_transaction_from_text",
              "draftId": "draft-location",
              "draftTransaction": {
                "draftId": "draft-location",
                "title": "Helio night market",
                "type": "expense",
                "amount": "500000",
                "placeName": "Helio Night Market",
                "address": "Duong 2/9, Da Nang",
                "lat": 16.0392,
                "lng": 108.2275
              },
              "requiresConfirmation": true
            }
            """.trimIndent()
        )

        val result = json.toAiChatResponse()
        val location = result.draftTransaction?.location

        assertNotNull(location)
        assertEquals("Helio Night Market", location?.placeName)
        assertEquals(16.0392, location?.latitude ?: 0.0, 0.0001)
        assertEquals(108.2275, location?.longitude ?: 0.0, 0.0001)
    }
}
