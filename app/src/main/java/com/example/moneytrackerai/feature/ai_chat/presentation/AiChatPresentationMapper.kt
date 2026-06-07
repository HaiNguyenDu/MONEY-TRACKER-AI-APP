package com.example.moneytrackerai.feature.ai_chat.presentation

import com.example.moneytrackerai.feature.ai_chat.domain.model.AiBudgetDraft
import com.example.moneytrackerai.feature.ai_chat.domain.model.AiChatResponse
import com.example.moneytrackerai.feature.ai_chat.domain.model.AiConversationMessage
import com.example.moneytrackerai.feature.ai_chat.domain.model.AiConversationMessageRole
import com.example.moneytrackerai.feature.ai_chat.domain.model.AiDraftState
import com.example.moneytrackerai.feature.ai_chat.domain.model.AiDraftStatus
import com.example.moneytrackerai.feature.ai_chat.domain.model.AiIntent
import com.example.moneytrackerai.feature.ai_chat.domain.model.AiReportCard
import com.example.moneytrackerai.feature.ai_chat.domain.model.AiSuggestedOption
import com.example.moneytrackerai.feature.ai_chat.domain.model.AiTransactionDraft
import com.example.moneytrackerai.feature.ai_chat.domain.model.AiTransactionDraftItem
import java.math.BigDecimal
import java.text.DateFormat
import java.text.DecimalFormat
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID

internal fun AiChatResponse.toUiModel(): AiChatMessageUiModel {
    val draftDomain = draftTransaction
    val draft = draftDomain?.toUiModel(source = source ?: draftDomain.source)
    val budgetDraft = draftBudget?.toUiModel()
    val type = when {
        intent == AiIntent.Clarification || isClarificationPrompt(
            suggestedOptions = suggestedOptions,
            requiresConfirmation = requiresConfirmation,
            draftState = draftState,
        ) -> AiChatMessageUiType.Clarification
        budgetDraft != null || !draftBudgetId.isNullOrBlank() -> AiChatMessageUiType.BudgetDraft
        intent == AiIntent.ScanBill && draft != null -> AiChatMessageUiType.BillScanDraft
        draft?.hasLocation == true -> AiChatMessageUiType.TransactionDraftLocation
        draft != null -> AiChatMessageUiType.TransactionDraft
        intent == AiIntent.FinancialReportQuestion -> AiChatMessageUiType.ReportSummary
        else -> AiChatMessageUiType.Text
    }
    return AiChatMessageUiModel(
        id = messageId?.takeIf { it.isNotBlank() } ?: UUID.randomUUID().toString(),
        role = AiChatMessageUiRole.Assistant,
        text = message.ifBlank { defaultMessageFor(type) },
        createdAtText = "",
        type = type,
        draftId = draftId ?: draftBudgetId ?: budgetDraft?.id,
        draftTransaction = draft,
        draftBudget = budgetDraft,
        suggestedOptions = suggestedOptions.map { it.toUiModel() },
        reportCards = reportCards.map { it.toUiModel() },
        requiresConfirmation = requiresConfirmation,
        status = status.toUiModel(),
        draftState = draftState?.toUiModel(),
        warnings = warnings + draftDomain?.warnings.orEmpty() + draftDomain?.let {
            if (it.needsReview) listOf("Cần xem lại") else emptyList()
        }.orEmpty() + budgetDraft?.warnings.orEmpty() + budgetDraft?.let {
            if (it.needsReview) listOf("Cần xem lại") else emptyList()
        }.orEmpty(),
    )
}

internal fun AiConversationMessage.toUiModel(): AiChatMessageUiModel {
    if (role == AiConversationMessageRole.User) {
        val restoredImageUrl = imageUrls.firstOrNull { it.isNotBlank() }
        val hasRestoredImage = !restoredImageUrl.isNullOrBlank() || !uploadId.isNullOrBlank()
        return AiChatMessageUiModel(
            id = id,
            role = AiChatMessageUiRole.User,
            text = content,
            createdAtText = createdAt.orEmpty(),
            type = if (hasRestoredImage) AiChatMessageUiType.UserImage else AiChatMessageUiType.Text,
            remoteImageUrl = restoredImageUrl,
            uploadId = uploadId,
            uploadStatus = if (hasRestoredImage) UploadStatusUiModel.Uploaded else null,
        )
    }

    val draftDomain = draftTransaction
    val draft = draftDomain?.toUiModel(source = source ?: draftDomain.source)
    val budgetDraft = draftBudget?.toUiModel()
    val type = when {
        intent == AiIntent.Clarification || isClarificationPrompt(
            suggestedOptions = suggestedOptions,
            requiresConfirmation = requiresConfirmation,
            draftState = draftState,
        ) -> AiChatMessageUiType.Clarification
        intent == AiIntent.CreateBudgetFromText && (budgetDraft != null || !draftId.isNullOrBlank()) -> {
            AiChatMessageUiType.BudgetDraft
        }
        intent == AiIntent.ScanBill && (draft != null || !draftId.isNullOrBlank()) -> {
            AiChatMessageUiType.BillScanDraft
        }
        draft?.hasLocation == true -> AiChatMessageUiType.TransactionDraftLocation
        draft != null || (intent == AiIntent.CreateTransactionFromText && !draftId.isNullOrBlank()) -> {
            AiChatMessageUiType.TransactionDraft
        }
        intent == AiIntent.FinancialReportQuestion -> AiChatMessageUiType.ReportSummary
        else -> AiChatMessageUiType.Text
    }
    return AiChatMessageUiModel(
        id = id,
        role = AiChatMessageUiRole.Assistant,
        text = content.ifBlank { defaultMessageFor(type) },
        createdAtText = createdAt.orEmpty(),
        type = type,
        draftId = draftId,
        draftTransaction = draft,
        draftBudget = budgetDraft,
        suggestedOptions = suggestedOptions.map { it.toUiModel() },
        reportCards = reportCards.map { it.toUiModel() },
        requiresConfirmation = requiresConfirmation,
        status = status.toUiModel(),
        draftState = draftState?.toUiModel(),
        warnings = warnings + draftDomain?.warnings.orEmpty() + draftDomain?.let {
            if (it.needsReview) listOf("Cần xem lại") else emptyList()
        }.orEmpty() + budgetDraft?.warnings.orEmpty() + budgetDraft?.let {
            if (it.needsReview) listOf("Cần xem lại") else emptyList()
        }.orEmpty(),
    )
}

internal fun List<AiChatMessageUiModel>.resolveUserImageUrlsFromDrafts(): List<AiChatMessageUiModel> {
    val imageUrlByUploadId = mapNotNull { message ->
        val draft = message.draftTransaction ?: return@mapNotNull null
        val uploadId = draft.uploadId?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
        val imageUrl = draft.imageUrl?.takeIf { it.isNotBlank() }
            ?: draft.imageUrls.firstOrNull { it.isNotBlank() }
            ?: return@mapNotNull null
        uploadId to imageUrl
    }.toMap()

    if (imageUrlByUploadId.isEmpty()) return this

    return map { message ->
        val uploadId = message.uploadId?.takeIf { it.isNotBlank() }
        if (
            message.type == AiChatMessageUiType.UserImage &&
            message.remoteImageUrl.isNullOrBlank() &&
            uploadId != null
        ) {
            message.copy(remoteImageUrl = imageUrlByUploadId[uploadId])
        } else {
            message
        }
    }
}

internal fun progressMessageUiModel(
    id: String,
    step: AiChatProgressStepUiModel,
): AiChatMessageUiModel {
    return AiChatMessageUiModel(
        id = id,
        role = AiChatMessageUiRole.Assistant,
        text = "",
        createdAtText = "",
        type = AiChatMessageUiType.Progress,
        progressStep = step,
    )
}

internal fun errorMessageUiModel(
    title: String = "",
    message: String = "",
    retryAction: AiRetryActionUiModel? = null,
): AiChatMessageUiModel {
    return AiChatMessageUiModel(
        id = UUID.randomUUID().toString(),
        role = AiChatMessageUiRole.Assistant,
        text = message,
        createdAtText = "",
        type = AiChatMessageUiType.Error,
        errorTitle = title,
        errorCanRetry = retryAction != null,
        retryAction = retryAction,
    )
}

internal fun currentIsoTimestamp(): String {
    return SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }.format(Date())
}

internal fun String.isBillScanRequest(): Boolean {
    val value = lowercase()
    return value.contains("quét") || value.contains("quet") || value.contains("bill") || value.contains("scan")
}

private fun AiTransactionDraft.toUiModel(source: String?): AiTransactionDraftUiModel {
    val itemsTotal = items.mapNotNull { it.amount.toBigDecimalOrNullSafe() }
        .fold(BigDecimal.ZERO, BigDecimal::add)
        .takeIf { it > BigDecimal.ZERO }
        ?.let { formatMoney(it, currencyCode, type) }
    val draftLocation = location?.let {
        AiTransactionDraftLocationUiModel(
            placeName = it.placeName,
            address = it.address,
            latitude = it.latitude,
            longitude = it.longitude,
            externalPlaceId = it.externalPlaceId,
            provider = it.provider,
            source = it.source.toTransactionLocationSourceUi(),
        )
    } ?: fallbackLocationUiModel(source = source)
    return AiTransactionDraftUiModel(
        id = id,
        title = title?.takeIf { it.isNotBlank() } ?: "AI transaction draft",
        merchantName = merchantName,
        type = type,
        amount = amount,
        amountText = formatMoney(
            amount = amount.toBigDecimalOrNullSafe() ?: BigDecimal.ZERO,
            currencyCode = currencyCode,
            type = type,
        ),
        currencyCode = currencyCode,
        dateText = date.toDraftDisplayDate(),
        walletId = walletId,
        walletName = walletName,
        categoryId = categoryId,
        categoryName = categoryName,
        categoryDisplayName = categoryDisplayName,
        note = note,
        imageUrls = imageUrls,
        itemCount = items.size,
        itemsTotalText = itemsTotal,
        items = items.map { it.toUiModel(currencyCode = currencyCode) },
        needsReview = needsReview,
        confidence = confidence,
        placeName = placeName,
        address = address,
        source = source,
        uploadId = uploadId,
        imageUrl = imageUrl,
        location = draftLocation,
    )
}

private fun AiTransactionDraft.fallbackLocationUiModel(source: String?): AiTransactionDraftLocationUiModel? {
    val hasLocationData = !placeName.isNullOrBlank() ||
        !address.isNullOrBlank() ||
        latitude != null ||
        longitude != null
    if (!hasLocationData) return null
    return AiTransactionDraftLocationUiModel(
        placeName = placeName,
        address = address,
        latitude = latitude,
        longitude = longitude,
        externalPlaceId = null,
        provider = null,
        source = source.toTransactionLocationSourceUi(),
    )
}

private fun AiTransactionDraftItem.toUiModel(currencyCode: String): AiTransactionDraftItemUiModel {
    return AiTransactionDraftItemUiModel(
        name = name?.takeIf { it.isNotBlank() } ?: "Item",
        amountText = amount
            ?.toBigDecimalOrNullSafe()
            ?.let { formatMoney(amount = it, currencyCode = currencyCode, type = "item") },
    )
}

private fun AiBudgetDraft.toUiModel(): AiBudgetDraftUiModel {
    val normalizedProgress = progressPercent.coerceAtLeast(0.0)
    return AiBudgetDraftUiModel(
        id = id,
        name = name,
        amount = amount,
        spentAmount = spentAmount,
        remainingAmount = remainingAmount,
        amountText = formatMoney(
            amount = amount.toBigDecimalOrNullSafe() ?: BigDecimal.ZERO,
            currencyCode = currencyCode,
            type = "budget",
        ),
        spentAmountText = formatMoney(
            amount = spentAmount.toBigDecimalOrNullSafe() ?: BigDecimal.ZERO,
            currencyCode = currencyCode,
            type = "budget",
        ),
        remainingAmountText = remainingAmount
            ?.toBigDecimalOrNullSafe()
            ?.let { formatMoney(amount = it, currencyCode = currencyCode, type = "budget") },
        progressPercent = normalizedProgress,
        progressText = "${DecimalFormat("#,##0.#").format(normalizedProgress)}%",
        currencyCode = currencyCode,
        categoryId = categoryId,
        categoryName = categoryName,
        categoryDisplayName = categoryDisplayName,
        periodType = periodType,
        startDate = startDate,
        endDate = endDate,
        displayPeriod = displayPeriod.toBudgetPeriodDisplay(
            startDate = startDate,
            endDate = endDate,
            periodType = periodType,
        ),
        confidence = confidence,
        needsReview = needsReview,
        warnings = warnings,
        budgetId = budgetId,
    )
}

internal fun AiDraftStatus.toUiModel(): AiDraftStatusUiModel {
    return when (this) {
        AiDraftStatus.Pending -> AiDraftStatusUiModel.Pending
        AiDraftStatus.Confirmed -> AiDraftStatusUiModel.Confirmed
        AiDraftStatus.Rejected -> AiDraftStatusUiModel.Rejected
        AiDraftStatus.Expired -> AiDraftStatusUiModel.Expired
        AiDraftStatus.Failed -> AiDraftStatusUiModel.Failed
        AiDraftStatus.Unknown -> AiDraftStatusUiModel.Unknown
    }
}

internal fun AiSuggestedOption.toUiModel(): AiSuggestedOptionUiModel {
    return AiSuggestedOptionUiModel(
        id = id,
        name = name,
        type = type,
        kind = kind,
    )
}

private fun isClarificationPrompt(
    suggestedOptions: List<AiSuggestedOption>,
    requiresConfirmation: Boolean,
    draftState: AiDraftState?,
): Boolean {
    return suggestedOptions.isNotEmpty() &&
        !requiresConfirmation &&
        draftState == null
}

private fun AiReportCard.toUiModel(): AiReportCardUiModel {
    return AiReportCardUiModel(
        id = id,
        title = title,
        value = value,
        subtitle = subtitle,
        trend = trend,
    )
}

private fun defaultMessageFor(type: AiChatMessageUiType): String {
    return when (type) {
        AiChatMessageUiType.TransactionDraft,
        AiChatMessageUiType.TransactionDraftLocation,
        -> "AI created a transaction draft. Please review before saving."
        AiChatMessageUiType.BillScan,
        AiChatMessageUiType.BillScanDraft,
        -> "AI scanned the bill. Please review the draft."
        AiChatMessageUiType.BudgetDraft -> "AI created a budget draft. Please review before saving."
        AiChatMessageUiType.ReportSummary -> "AI report is ready."
        AiChatMessageUiType.Clarification -> "I need one more detail to continue."
        AiChatMessageUiType.UserImage,
        AiChatMessageUiType.Progress,
        AiChatMessageUiType.Text,
        AiChatMessageUiType.Loading,
        AiChatMessageUiType.Error,
        -> ""
    }
}

internal fun formatMoney(amount: BigDecimal, currencyCode: String, type: String): String {
    val absoluteAmount = amount.abs()
    val prefix = when {
        type.equals("income", ignoreCase = true) -> "+"
        type.equals("expense", ignoreCase = true) -> "-"
        amount.signum() < 0 -> "-"
        else -> ""
    }
    val formatted = if (currencyCode.equals("VND", ignoreCase = true)) {
        "${DecimalFormat("#,###").format(absoluteAmount)} đ"
    } else {
        runCatching {
            NumberFormat.getCurrencyInstance(Locale("vi", "VN")).apply {
                currency = java.util.Currency.getInstance(currencyCode)
                maximumFractionDigits = 2
            }.format(absoluteAmount)
        }.getOrElse {
            "${absoluteAmount.stripTrailingZeros().toPlainString()} $currencyCode"
        }
    }
    return "$prefix$formatted"
}

internal fun String?.toBigDecimalOrNullSafe(): BigDecimal? {
    return this?.trim()?.takeIf { it.isNotEmpty() }?.let {
        runCatching { BigDecimal(it) }.getOrNull()
    }
}

private fun String?.toDraftDisplayDate(): String? {
    val rawValue = this?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    val parsedDate = rawValue.parseAiIsoDate() ?: return rawValue

    return DateFormat
        .getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT, Locale.getDefault())
        .format(parsedDate)
}

private fun String?.toBudgetPeriodDisplay(
    startDate: String?,
    endDate: String?,
    periodType: String?,
): String {
    val start = startDate?.trim()?.parseAiIsoDate()
    val end = endDate?.trim()?.parseAiIsoDate()
    if (start != null && end != null) {
        val utc = TimeZone.getTimeZone("UTC")
        val monthFormat = SimpleDateFormat("'Tháng' MM/yyyy", Locale("vi", "VN")).apply {
            timeZone = utc
        }
        val dayFormat = SimpleDateFormat("dd/MM/yyyy", Locale("vi", "VN")).apply {
            timeZone = utc
        }
        val sameMonthFormat = SimpleDateFormat("yyyy-MM", Locale.US).apply {
            timeZone = utc
        }
        val sameMonth = sameMonthFormat.format(start) == sameMonthFormat.format(end)
        val isMonthly = periodType?.contains("month", ignoreCase = true) == true
        return if (isMonthly && sameMonth) {
            monthFormat.format(start)
        } else {
            "${dayFormat.format(start)} - ${dayFormat.format(end)}"
        }
    }

    val rawValue = this?.trim().orEmpty()
    return rawValue.takeUnless { it.isBlank() || it.contains("T00:00:00", ignoreCase = true) }
        ?: "Chọn kỳ ngân sách"
}

private fun String.parseAiIsoDate(): Date? {
    val rawValue = trim().takeIf { it.isNotEmpty() } ?: return null
    return listOf(
        "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
        "yyyy-MM-dd'T'HH:mm:ss'Z'",
        "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
        "yyyy-MM-dd'T'HH:mm:ssXXX",
        "yyyy-MM-dd",
    ).firstNotNullOfOrNull { pattern ->
        runCatching {
            SimpleDateFormat(pattern, Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }.parse(rawValue)
        }.getOrNull()
    }
}

private fun String?.toTransactionLocationSourceUi(): TransactionLocationSourceUi {
    return when (this?.trim()) {
        "MANUAL_SEARCH" -> TransactionLocationSourceUi.MANUAL_SEARCH
        "AI_TEXT_EXTRACTED" -> TransactionLocationSourceUi.AI_TEXT_EXTRACTED
        "BILL_EXTRACTED" -> TransactionLocationSourceUi.BILL_EXTRACTED
        "CURRENT_LOCATION" -> TransactionLocationSourceUi.CURRENT_LOCATION
        "MANUAL_PICK" -> TransactionLocationSourceUi.MANUAL_PICK
        "MERCHANT_INFERRED" -> TransactionLocationSourceUi.MERCHANT_INFERRED
        else -> TransactionLocationSourceUi.UNKNOWN
    }
}
