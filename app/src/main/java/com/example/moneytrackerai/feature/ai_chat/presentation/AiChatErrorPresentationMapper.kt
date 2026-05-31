package com.example.moneytrackerai.feature.ai_chat.presentation

import com.example.moneytrackerai.core.common.notification.AppNotificationType
import com.example.moneytrackerai.core.common.result.AppError
import com.example.moneytrackerai.shared.component.UiMessage

internal data class AiChatFeedback(
    val message: UiMessage,
    val type: AppNotificationType,
)

internal fun AppError.toPlainMessage(fallback: String): String {
    if (isBillScanNotReceipt()) {
        return "Ảnh này không phải hóa đơn. Vui lòng chụp/tải ảnh hóa đơn hợp lệ."
    }
    return when (this) {
        AppError.Network -> "Network issue. Please check your connection."
        AppError.Timeout -> "The request timed out. Please try again."
        is AppError.Unauthorized -> message ?: "Your session expired. Please sign in again."
        is AppError.Forbidden -> message ?: "You do not have permission for this action."
        is AppError.NotFound -> message ?: "Requested data was not found."
        is AppError.Validation -> details.firstOrNull() ?: message ?: fallback
        is AppError.Server -> message ?: fallback
        is AppError.Unknown -> message ?: fallback
    }
}

internal fun AppError.toBillScanFailureTitle(): String {
    return if (isBillScanNotReceipt()) {
        "Ảnh không phải hóa đơn"
    } else {
        "Scan failed"
    }
}

internal fun AppError.toConfirmDraftFeedback(): AiChatFeedback {
    return when (this) {
        AppError.Network,
        AppError.Timeout,
        -> AiChatFeedback(UiMessage.AiChatNetworkRetry, AppNotificationType.Error)
        is AppError.Unauthorized -> AiChatFeedback(UiMessage.AiChatDraftConfirmFailed, AppNotificationType.Error)
        is AppError.Forbidden -> AiChatFeedback(UiMessage.AiChatDraftConfirmForbidden, AppNotificationType.Error)
        is AppError.NotFound -> AiChatFeedback(UiMessage.AiChatDraftNotFound, AppNotificationType.Error)
        is AppError.Validation -> {
            val rawMessages = listOfNotNull(message) + details
            val isAlreadyHandled = rawMessages.any { value ->
                val normalized = value.lowercase()
                normalized.contains("already") || normalized.contains("handled")
            }
            if (isAlreadyHandled) {
                AiChatFeedback(UiMessage.AiChatDraftAlreadyHandled, AppNotificationType.Warning)
            } else {
                AiChatFeedback(UiMessage.AiChatReviewWalletCategory, AppNotificationType.Warning)
            }
        }
        is AppError.Server,
        is AppError.Unknown,
        -> AiChatFeedback(UiMessage.AiChatDraftConfirmFailed, AppNotificationType.Error)
    }
}

internal fun AppError.toConfirmBudgetDraftFeedback(): AiChatFeedback {
    return when (this) {
        AppError.Network,
        AppError.Timeout,
        -> AiChatFeedback(UiMessage.AiChatNetworkRetry, AppNotificationType.Error)
        is AppError.Unauthorized -> AiChatFeedback(UiMessage.AiChatDraftConfirmFailed, AppNotificationType.Error)
        is AppError.Forbidden,
        is AppError.NotFound,
        -> AiChatFeedback(UiMessage.AiChatBudgetDraftNotFound, AppNotificationType.Error)
        is AppError.Validation -> {
            val rawMessages = listOfNotNull(message) + details
            val isAlreadyHandled = rawMessages.any { value ->
                val normalized = value.lowercase()
                normalized.contains("already") ||
                    normalized.contains("handled") ||
                    normalized.contains("processed")
            }
            if (isAlreadyHandled) {
                AiChatFeedback(UiMessage.AiChatDraftAlreadyHandled, AppNotificationType.Warning)
            } else {
                AiChatFeedback(UiMessage.AiChatReviewBudgetDraft, AppNotificationType.Warning)
            }
        }
        is AppError.Server,
        is AppError.Unknown,
        -> AiChatFeedback(UiMessage.AiChatBudgetDraftConfirmFailed, AppNotificationType.Error)
    }
}

private fun AppError.isBillScanNotReceipt(): Boolean {
    return this is AppError.Validation &&
        (
            code.equals(BillScanNotReceiptCode, ignoreCase = true) ||
                details.any { it.equals(BillScanNotReceiptCode, ignoreCase = true) }
            )
}

private const val BillScanNotReceiptCode = "BILL_SCAN_NOT_RECEIPT"
