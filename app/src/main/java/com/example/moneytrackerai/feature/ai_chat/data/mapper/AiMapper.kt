package com.example.moneytrackerai.feature.ai_chat.data.mapper

import com.example.moneytrackerai.feature.ai_chat.data.remote.dto.AiBillScanResponseDto
import com.example.moneytrackerai.feature.ai_chat.data.remote.dto.AiBudgetDraftDto
import com.example.moneytrackerai.feature.ai_chat.data.remote.dto.AiChatResponseDto
import com.example.moneytrackerai.feature.ai_chat.data.remote.dto.AiConversationDto
import com.example.moneytrackerai.feature.ai_chat.data.remote.dto.AiConversationHistoryResponseDto
import com.example.moneytrackerai.feature.ai_chat.data.remote.dto.AiConversationMessagesResponseDto
import com.example.moneytrackerai.feature.ai_chat.data.remote.dto.AiConversationMessageDto
import com.example.moneytrackerai.feature.ai_chat.data.remote.dto.AiDraftStateDto
import com.example.moneytrackerai.feature.ai_chat.data.remote.dto.AiMessageCursorDto
import com.example.moneytrackerai.feature.ai_chat.data.remote.dto.AiPageInfoDto
import com.example.moneytrackerai.feature.ai_chat.data.remote.dto.AiTransactionDraftDto
import com.example.moneytrackerai.feature.ai_chat.data.remote.dto.AiTransactionDraftItemDto
import com.example.moneytrackerai.feature.ai_chat.data.remote.dto.AiTransactionDraftLocationDto
import com.example.moneytrackerai.feature.ai_chat.data.remote.dto.ConfirmAiBudgetDraftResponseDto
import com.example.moneytrackerai.feature.ai_chat.data.remote.dto.ConfirmAiDraftResponseDto
import com.example.moneytrackerai.feature.ai_chat.data.remote.dto.RejectAiDraftResponseDto
import com.example.moneytrackerai.feature.ai_chat.domain.model.AiBudgetDraft
import com.example.moneytrackerai.feature.ai_chat.domain.model.AiChatResponse
import com.example.moneytrackerai.feature.ai_chat.domain.model.AiConversation
import com.example.moneytrackerai.feature.ai_chat.domain.model.AiConversationHistory
import com.example.moneytrackerai.feature.ai_chat.domain.model.AiConversationMessage
import com.example.moneytrackerai.feature.ai_chat.domain.model.AiConversationMessageRole
import com.example.moneytrackerai.feature.ai_chat.domain.model.AiConversationPage
import com.example.moneytrackerai.feature.ai_chat.domain.model.AiDraftState
import com.example.moneytrackerai.feature.ai_chat.domain.model.AiDraftStatus
import com.example.moneytrackerai.feature.ai_chat.domain.model.AiIntent
import com.example.moneytrackerai.feature.ai_chat.domain.model.AiMessageCursor
import com.example.moneytrackerai.feature.ai_chat.domain.model.AiReportCard
import com.example.moneytrackerai.feature.ai_chat.domain.model.AiSuggestedOption
import com.example.moneytrackerai.feature.ai_chat.domain.model.AiTransactionDraft
import com.example.moneytrackerai.feature.ai_chat.domain.model.AiTransactionDraftItem
import com.example.moneytrackerai.feature.ai_chat.domain.model.AiTransactionDraftLocation
import com.example.moneytrackerai.feature.ai_chat.domain.model.ConfirmAiBudgetDraftResult
import com.example.moneytrackerai.feature.ai_chat.domain.model.ConfirmAiDraftResult
import com.example.moneytrackerai.feature.ai_chat.domain.model.RejectAiDraftResult
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.Normalizer

fun JsonElement.toAiChatResponse(): AiChatResponse {
    val dto = toAiChatResponseDto()
    val responseData = dto.data
    val budgetDraft = (dto.draftBudget ?: dto.budgetDraft)?.toDomain(
        fallbackId = dto.draftBudgetId ?: dto.budgetDraftId,
        fallbackStatus = null,
    )
    val resolvedBudgetDraftId = dto.draftBudgetId
        ?: dto.budgetDraftId
        ?: budgetDraft?.id
    val hasDraft = dto.draftTransaction != null ||
        budgetDraft != null ||
        !dto.draftId.isNullOrBlank() ||
        !resolvedBudgetDraftId.isNullOrBlank()
    val intent = AiIntent.fromRaw(dto.intent)
    val explicitStatus = responseData.explicitDraftStatus()
        ?: this.explicitDraftStatus()
        ?: dto.message.handledStatusOrNull()
    val isClarificationDraft = intent == AiIntent.Clarification && hasDraft && explicitStatus == null
    val status = if (isClarificationDraft) {
        AiDraftStatus.Unknown
    } else {
        draftStatus(
            requiresConfirmation = dto.requiresConfirmation,
            explicitStatus = explicitStatus,
            hasDraft = hasDraft,
        )
    }
    val backendDraftState = dto.draftState?.toDomain(fallbackDraftId = dto.draftId ?: resolvedBudgetDraftId)
    val draftState = if (isClarificationDraft) {
        null
    } else {
        backendDraftState ?: synthesizedDraftState(
            draftId = dto.draftId ?: resolvedBudgetDraftId,
            status = status,
            hasDraft = hasDraft,
            budgetId = budgetDraft?.budgetId,
        )
    }
    return AiChatResponse(
        conversationId = dto.conversationId,
        messageId = dto.messageId,
        intent = intent,
        message = dto.message.orEmpty(),
        data = responseData,
        draftId = dto.draftId ?: resolvedBudgetDraftId,
        draftTransaction = dto.draftTransaction?.toDomain(),
        draftBudgetId = resolvedBudgetDraftId,
        draftBudget = budgetDraft,
        suggestedOptions = responseData.suggestedOptions(),
        reportCards = responseData.reportCards(),
        requiresConfirmation = dto.requiresConfirmation == true,
        status = status,
        draftState = draftState,
        confidence = dto.confidence,
        warnings = dto.warnings.orEmpty(),
        source = dto.source,
        durationMs = dto.durationMs,
    )
}

fun JsonElement.toAiBillScanResponse(): AiChatResponse {
    val dto = toAiBillScanResponseDto()
    val hasDraft = dto.draftTransaction != null || !dto.draftId.isNullOrBlank()
    val status = draftStatus(
        requiresConfirmation = dto.requiresConfirmation,
        explicitStatus = this.explicitDraftStatus() ?: dto.message.handledStatusOrNull(),
        hasDraft = hasDraft,
    )
    return AiChatResponse(
        conversationId = dto.conversationId,
        messageId = null,
        intent = AiIntent.fromRaw(dto.intent ?: "scan_bill"),
        message = dto.message.orEmpty(),
        data = this,
        draftId = dto.draftId,
        draftTransaction = dto.draftTransaction?.toDomain(),
        draftBudgetId = null,
        draftBudget = null,
        suggestedOptions = emptyList(),
        reportCards = this.reportCards(),
        requiresConfirmation = dto.requiresConfirmation == true,
        status = status,
        draftState = synthesizedDraftState(
            draftId = dto.draftId,
            status = status,
            hasDraft = hasDraft,
        ),
        confidence = dto.confidence,
        warnings = dto.warnings.orEmpty(),
        source = dto.source,
        durationMs = dto.durationMs,
    )
}

fun JsonElement.toConfirmAiDraftResult(): ConfirmAiDraftResult {
    val dto = toConfirmAiDraftResponseDto()
    return ConfirmAiDraftResult(
        message = dto.message.orEmpty(),
        draftId = dto.draftId.orEmpty(),
        transactionId = dto.transactionId,
    )
}

fun JsonElement.toRejectAiDraftResult(): RejectAiDraftResult {
    val dto = toRejectAiDraftResponseDto()
    return RejectAiDraftResult(
        success = dto.success == true,
        draftId = dto.draftId.orEmpty(),
        status = dto.status.orEmpty(),
    )
}

fun JsonElement.toConfirmAiBudgetDraftResult(): ConfirmAiBudgetDraftResult {
    val dto = toConfirmAiBudgetDraftResponseDto()
    return ConfirmAiBudgetDraftResult(
        message = dto.message.orEmpty(),
        draftId = dto.draftId.orEmpty(),
        budgetId = dto.budgetId,
    )
}

fun JsonElement.toAiConversationHistory(): AiConversationHistory {
    val dto = toAiConversationHistoryResponseDto()
    return AiConversationHistory(
        conversation = dto.conversation?.toDomain(),
        messages = dto.messages.orEmpty().map { it.toDomain() },
        hasMoreBefore = dto.pageInfo?.hasMoreBefore == true,
        oldestCursor = dto.pageInfo?.oldestCursor?.toDomain(),
    )
}

fun JsonElement.toAiConversationMessages(): List<AiConversationMessage> {
    return toAiConversationPage().messages
}

fun JsonElement.toAiConversationPage(): AiConversationPage {
    val dto = toAiConversationMessagesResponseDto()
    val messages = (dto.data ?: dto.messages).orEmpty().map { it.toDomain() }
    return AiConversationPage(
        messages = messages,
        hasMoreBefore = dto.pageInfo?.hasMoreBefore == true,
        oldestCursor = dto.pageInfo?.oldestCursor?.toDomain(),
    )
}

private fun AiTransactionDraftDto.toDomain(): AiTransactionDraft {
    val resolvedLocation = location?.toDomain() ?: toFallbackLocation()
    return AiTransactionDraft(
        id = id,
        source = source,
        title = title,
        merchantName = merchantName,
        type = type ?: "expense",
        amount = amount ?: "0",
        currencyCode = currencyCode ?: "VND",
        date = date,
        walletId = walletId,
        walletName = walletName,
        categoryId = categoryId,
        categoryName = categoryName,
        categoryDisplayName = categoryDisplayName.takeIfNotBlank(),
        note = note,
        uploadId = uploadId,
        imageUrl = imageUrl,
        imageUrls = imageUrls.orEmpty(),
        uploadIds = uploadIds.orEmpty(),
        items = items.orEmpty().map { it.toDomain() },
        isAiDetection = isAiDetection != false,
        needsReview = needsReview == true,
        confidence = confidence,
        warnings = warnings.orEmpty(),
        placeName = placeName,
        address = address,
        latitude = latitude,
        longitude = longitude,
        location = resolvedLocation,
    )
}

private fun AiTransactionDraftDto.toFallbackLocation(): AiTransactionDraftLocation? {
    val hasLocationData = !placeName.isNullOrBlank() ||
        !address.isNullOrBlank() ||
        latitude != null ||
        longitude != null
    if (!hasLocationData) return null
    return AiTransactionDraftLocation(
        placeName = placeName,
        address = address,
        latitude = latitude,
        longitude = longitude,
        externalPlaceId = null,
        provider = null,
        source = source,
    )
}

private fun AiTransactionDraftLocationDto.toDomain(): AiTransactionDraftLocation {
    return AiTransactionDraftLocation(
        placeName = placeName,
        address = address,
        latitude = latitude,
        longitude = longitude,
        externalPlaceId = externalPlaceId,
        provider = provider,
        source = source,
    )
}

private fun AiConversationDto.toDomain(): AiConversation? {
    val conversationId = id?.takeIf { it.isNotBlank() } ?: return null
    return AiConversation(
        id = conversationId,
        title = title,
        intent = AiIntent.fromRaw(intent),
        type = type,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )
}

private fun AiConversationMessageDto.toDomain(): AiConversationMessage {
    val metadataObject = metadata?.takeIf { it.isJsonObject }?.asJsonObject ?: JsonObject()
    val dataElement = metadataObject.get("data")
    val dataObject = dataElement?.takeIf { it.isJsonObject }?.asJsonObject
    val draftObject = metadataObject.draftObject()
    val draft = draftObject?.toAiTransactionDraftDto()?.toDomain()
    val rawIntent = AiIntent.fromRaw(metadataObject.stringMember("intent"))
    val budgetDraftObject = metadataObject.budgetDraftObject()
        ?: dataObject?.budgetDraftObject()
    val restoredBudgetDraftId = metadataObject.stringMember("draftBudgetId")
        ?: metadataObject.stringMember("budgetDraftId")
        ?: budgetDraftObject?.stringMember("id")
    val budgetDraft = budgetDraftObject?.toAiBudgetDraftDto()?.toDomain(
        fallbackId = restoredBudgetDraftId,
        fallbackStatus = null,
    )
    val requiresConfirmation = metadataObject.booleanMember("requiresConfirmation")
    val restoredDraftId = metadataObject.stringMember("draftId")
        ?: restoredBudgetDraftId
        ?: draftObject?.stringMember("draftId")
    val hasRestoredDraft = draft != null || budgetDraft != null || !restoredDraftId.isNullOrBlank()
    val restoredSuggestedOptions = dataElement.suggestedOptions().ifEmpty { metadataObject.suggestedOptions() }
    val isRestoredClarification = rawIntent == AiIntent.Clarification ||
        (
            restoredSuggestedOptions.isNotEmpty() &&
                requiresConfirmation == false &&
                draftState == null
            ) ||
        dataObject?.looksLikePendingClarification() == true ||
        metadataObject.looksLikePendingClarification()
    val intent = if (isRestoredClarification) AiIntent.Clarification else rawIntent
    val legacyStatus = metadataObject.explicitDraftStatus()
        ?: dataElement.explicitDraftStatus()
        ?: draftObject?.explicitDraftStatus()
        ?: content.handledStatusOrNull()
    val restoredDraftState = draftState?.toDomain(fallbackDraftId = restoredDraftId)
        ?: legacyStatus?.toLegacyDraftState(draftId = restoredDraftId)
        ?: if (requiresConfirmation == true && (draft != null || budgetDraft != null)) {
            AiDraftStatus.Pending.toLegacyDraftState(draftId = restoredDraftId)
        } else {
            null
        }
    val resolvedStatus = restoredDraftState?.status
        ?: if (hasRestoredDraft) AiDraftStatus.Unknown else AiDraftStatus.Pending
    val restoredImageUrls = imageUrls.orEmpty()
        .ifEmpty { metadataObject.imageUrlList() }
        .ifEmpty { dataObject.imageUrlList() }
        .ifEmpty { draft?.imageUrls.orEmpty() }
    val restoredUploadId = metadataObject.stringMember("uploadId")
        ?: dataObject?.stringMember("uploadId")
        ?: draft?.uploadId
        ?: draft?.uploadIds?.firstOrNull()
    return AiConversationMessage(
        id = id?.takeIf { it.isNotBlank() } ?: java.util.UUID.randomUUID().toString(),
        role = when (role?.lowercase()) {
            "user" -> AiConversationMessageRole.User
            else -> AiConversationMessageRole.Assistant
        },
        content = content.orEmpty(),
        imageUrls = restoredImageUrls,
        uploadId = restoredUploadId,
        intent = intent,
        draftId = restoredDraftState?.draftId ?: restoredDraftId,
        draftTransaction = draft,
        draftBudget = budgetDraft,
        data = dataElement,
        suggestedOptions = restoredSuggestedOptions,
        reportCards = dataElement.reportCards().ifEmpty { metadataObject.reportCards() },
        requiresConfirmation = requiresConfirmation == true,
        status = resolvedStatus,
        draftState = restoredDraftState,
        confidence = metadataObject.doubleMember("confidence"),
        warnings = metadataObject.stringArrayMember("warnings"),
        source = metadataObject.stringMember("source"),
        createdAt = createdAt,
    )
}

private fun AiTransactionDraftItemDto.toDomain(): AiTransactionDraftItem {
    return AiTransactionDraftItem(
        name = name,
        quantity = quantity,
        unitPrice = unitPrice,
        amount = amount,
        categoryId = categoryId,
        categoryName = categoryName,
        categoryDisplayName = categoryDisplayName.takeIfNotBlank(),
        isAiDetection = isAiDetection == true,
        isAutoGenerated = isAutoGenerated == true,
    )
}

private fun AiBudgetDraftDto.toDomain(
    fallbackId: String?,
    fallbackStatus: AiDraftStatus?,
): AiBudgetDraft? {
    val resolvedId = id?.takeIf { it.isNotBlank() }
        ?: fallbackId?.takeIf { it.isNotBlank() }
        ?: return null
    val resolvedStatus = status.toDraftStatusOrNull() ?: fallbackStatus ?: AiDraftStatus.Pending
    val warningsValue = warnings.orEmpty() + listOfNotNull(warning?.takeIf { it.isNotBlank() })
    val amountValue = amount?.takeIf { it.isNotBlank() } ?: "0"
    val spentValue = spentAmount?.takeIf { it.isNotBlank() } ?: "0"
    val remainingValue = remainingAmount?.takeIf { it.isNotBlank() }
        ?: calculateBudgetRemainingAmount(amount = amountValue, spentAmount = spentValue)
    val progressValue = calculateBudgetProgressPercent(
        amount = amountValue,
        spentAmount = spentValue,
        explicitPercent = progressPercent ?: usedPercent,
    )
    val currency = currencyCode?.takeIf { it.isNotBlank() } ?: "VND"
    val period = buildDisplayPeriod(
        periodType = periodType,
        startDate = startDate,
        endDate = endDate,
        month = month,
        year = year,
    )
    val allowsActions = resolvedStatus == AiDraftStatus.Pending
    return AiBudgetDraft(
        id = resolvedId,
        name = name?.takeIf { it.isNotBlank() } ?: "AI budget draft",
        amount = amountValue,
        spentAmount = spentValue,
        remainingAmount = remainingValue,
        progressPercent = progressValue,
        currencyCode = currency,
        categoryId = categoryId,
        categoryName = categoryName,
        categoryDisplayName = categoryDisplayName.takeIfNotBlank(),
        periodType = periodType,
        startDate = startDate,
        endDate = endDate,
        displayPeriod = period,
        confidence = confidence,
        needsReview = needsReview == true,
        warnings = warningsValue,
        status = resolvedStatus,
        canConfirm = allowsActions,
        canReject = allowsActions,
        budgetId = budgetId?.takeIf { it.isNotBlank() },
    )
}

private fun JsonElement.toAiChatResponseDto(): AiChatResponseDto {
    val root = normalizedObject()
    val dataObject = root.objectMember("data")
    val payload = dataObject?.objectMember("result")
        ?: dataObject?.objectMember("response")
        ?: dataObject
        ?: root
    val metadata = payload.objectMember("metadata")
        ?: dataObject?.objectMember("metadata")
        ?: root.objectMember("metadata")
    val draftObject = payload.draftObject()
        ?: payload.takeIf { it.looksLikeTransactionDraft() }
        ?: metadata?.draftObject()
        ?: metadata?.takeIf { it.looksLikeTransactionDraft() }
        ?: dataObject?.draftObject()
        ?: dataObject?.takeIf { it.looksLikeTransactionDraft() }
        ?: root.draftObject()
        ?: root.takeIf { it.looksLikeTransactionDraft() }
    val budgetDraftObject = payload.budgetDraftObject()
        ?: payload.takeIf { it.looksLikeBudgetDraft() }
        ?: metadata?.budgetDraftObject()
        ?: metadata?.takeIf { it.looksLikeBudgetDraft() }
        ?: dataObject?.budgetDraftObject()
        ?: dataObject?.takeIf { it.looksLikeBudgetDraft() }
        ?: root.budgetDraftObject()
        ?: root.takeIf { it.looksLikeBudgetDraft() }
    val resolvedIntent = payload.stringMember("intent")
        ?: metadata?.stringMember("intent")
        ?: root.stringMember("intent")
    return AiChatResponseDto(
        conversationId = payload.stringMember("conversationId")
            ?: metadata?.stringMember("conversationId")
            ?: root.stringMember("conversationId"),
        messageId = payload.stringMember("messageId")
            ?: metadata?.stringMember("messageId")
            ?: root.stringMember("messageId"),
        intent = resolvedIntent,
        message = payload.stringMember("message") ?: root.stringMember("message"),
        data = payload.get("data") ?: dataObject ?: payload,
        draftId = payload.stringMember("draftId")
            ?: metadata?.stringMember("draftId")
            ?: root.stringMember("draftId")
            ?: draftObject?.stringMember("draftId")
            ?: draftObject?.stringMember("id"),
        draftTransaction = draftObject?.toAiTransactionDraftDto(),
        draftBudgetId = payload.stringMember("draftBudgetId")
            ?: metadata?.stringMember("draftBudgetId")
            ?: root.stringMember("draftBudgetId")
            ?: budgetDraftObject?.stringMember("id"),
        budgetDraftId = payload.stringMember("budgetDraftId")
            ?: metadata?.stringMember("budgetDraftId")
            ?: root.stringMember("budgetDraftId")
            ?: budgetDraftObject?.stringMember("id"),
        draftBudget = budgetDraftObject?.toAiBudgetDraftDto(),
        budgetDraft = budgetDraftObject?.toAiBudgetDraftDto(),
        requiresConfirmation = payload.booleanMember("requiresConfirmation")
            ?: metadata?.booleanMember("requiresConfirmation")
            ?: root.booleanMember("requiresConfirmation"),
        confidence = payload.doubleMember("confidence")
            ?: metadata?.doubleMember("confidence")
            ?: root.doubleMember("confidence"),
        warnings = payload.stringArrayMember("warnings")
            .ifEmpty { metadata?.stringArrayMember("warnings").orEmpty() }
            .ifEmpty { root.stringArrayMember("warnings") },
        source = payload.stringMember("source")
            ?: metadata?.stringMember("source")
            ?: root.stringMember("source"),
        durationMs = payload.longMember("durationMs")
            ?: metadata?.longMember("durationMs")
            ?: root.longMember("durationMs"),
        draftState = payload.objectMember("draftState")?.toAiDraftStateDto()
            ?: metadata?.objectMember("draftState")?.toAiDraftStateDto()
            ?: dataObject?.objectMember("draftState")?.toAiDraftStateDto()
            ?: root.objectMember("draftState")?.toAiDraftStateDto(),
    )
}

private fun JsonElement.toAiBillScanResponseDto(): AiBillScanResponseDto {
    val root = normalizedObject()
    val dataObject = root.objectMember("data")
    val payload = dataObject?.objectMember("result")
        ?: dataObject?.objectMember("scan")
        ?: dataObject
        ?: root
    val metadata = payload.objectMember("metadata")
        ?: dataObject?.objectMember("metadata")
        ?: root.objectMember("metadata")
    val draftObject = payload.draftObject()
        ?: metadata?.draftObject()
        ?: dataObject?.draftObject()
        ?: root.draftObject()
    return AiBillScanResponseDto(
        conversationId = payload.stringMember("conversationId")
            ?: metadata?.stringMember("conversationId")
            ?: root.stringMember("conversationId"),
        intent = payload.stringMember("intent") ?: "scan_bill",
        message = payload.stringMember("message") ?: root.stringMember("message"),
        draftId = payload.stringMember("draftId")
            ?: metadata?.stringMember("draftId")
            ?: root.stringMember("draftId")
            ?: draftObject?.stringMember("draftId")
            ?: draftObject?.stringMember("id"),
        draftTransaction = draftObject?.toAiTransactionDraftDto(),
        requiresConfirmation = payload.booleanMember("requiresConfirmation")
            ?: metadata?.booleanMember("requiresConfirmation"),
        confidence = payload.doubleMember("confidence") ?: metadata?.doubleMember("confidence"),
        needsReview = payload.booleanMember("needsReview"),
        warnings = payload.stringArrayMember("warnings")
            .ifEmpty { metadata?.stringArrayMember("warnings").orEmpty() },
        source = payload.stringMember("source") ?: metadata?.stringMember("source"),
        durationMs = payload.longMember("durationMs") ?: metadata?.longMember("durationMs"),
    )
}

private fun JsonElement.toConfirmAiDraftResponseDto(): ConfirmAiDraftResponseDto {
    val root = normalizedObject()
    val data = root.objectMember("data")
    val payload = data?.objectMember("result")
        ?: data?.objectMember("response")
        ?: data
        ?: root
    val transaction = payload.objectMember("transaction")
        ?: data?.objectMember("transaction")
        ?: root.objectMember("transaction")
    return ConfirmAiDraftResponseDto(
        message = payload.stringMember("message") ?: root.stringMember("message"),
        draftId = payload.stringMember("draftId")
            ?: root.stringMember("draftId")
            ?: payload.objectMember("draft")?.stringMember("id"),
        transactionId = transaction?.stringId()
            ?: payload.stringMember("transactionId")
            ?: data?.stringMember("transactionId")
            ?: root.stringMember("transactionId"),
    )
}

private fun JsonElement.toConfirmAiBudgetDraftResponseDto(): ConfirmAiBudgetDraftResponseDto {
    val root = normalizedObject()
    val data = root.objectMember("data")
    val payload = data?.objectMember("result")
        ?: data?.objectMember("response")
        ?: data
        ?: root
    val budget = payload.objectMember("budget")
        ?: data?.objectMember("budget")
        ?: root.objectMember("budget")
    return ConfirmAiBudgetDraftResponseDto(
        message = payload.stringMember("message") ?: root.stringMember("message"),
        draftId = payload.stringMember("draftId")
            ?: root.stringMember("draftId")
            ?: payload.objectMember("draft")?.stringMember("id"),
        budgetId = budget?.stringId()
            ?: payload.stringMember("budgetId")
            ?: data?.stringMember("budgetId")
            ?: root.stringMember("budgetId"),
    )
}

private fun JsonElement.toRejectAiDraftResponseDto(): RejectAiDraftResponseDto {
    val root = normalizedObject()
    val data = root.objectMember("data")
    return RejectAiDraftResponseDto(
        success = root.booleanMember("success") ?: data?.booleanMember("success"),
        draftId = root.stringMember("draftId") ?: data?.stringMember("draftId"),
        status = root.stringMember("status") ?: data?.stringMember("status"),
    )
}

private fun JsonElement.toAiConversationHistoryResponseDto(): AiConversationHistoryResponseDto {
    val root = normalizedObject()
    val payload = root.objectMember("data") ?: root
    return AiConversationHistoryResponseDto(
        conversation = payload.objectMember("conversation")?.toAiConversationDto()
            ?: root.objectMember("conversation")?.toAiConversationDto(),
        messages = payload.arrayMemberRaw("messages")?.mapNotNull { element ->
            element.takeIf { it.isJsonObject }?.asJsonObject?.toAiConversationMessageDto()
        },
        pageInfo = payload.objectMember("pageInfo")?.toAiPageInfoDto()
            ?: root.objectMember("pageInfo")?.toAiPageInfoDto(),
    )
}

private fun JsonElement.toAiConversationMessagesResponseDto(): AiConversationMessagesResponseDto {
    val root = normalizedObject()
    val dataObject = root.objectMember("data")
    val dataArray = root.arrayMemberRaw("data")
    val dataMessages = dataArray?.mapNotNull { element ->
        element.takeIf { it.isJsonObject }?.asJsonObject?.toAiConversationMessageDto()
    } ?: dataObject?.arrayMemberRaw("messages")?.mapNotNull { element ->
        element.takeIf { it.isJsonObject }?.asJsonObject?.toAiConversationMessageDto()
    }
    val messages = root.arrayMemberRaw("messages")?.mapNotNull { element ->
        element.takeIf { it.isJsonObject }?.asJsonObject?.toAiConversationMessageDto()
    }
    return AiConversationMessagesResponseDto(
        data = dataMessages,
        messages = messages,
        pageInfo = root.objectMember("pageInfo")?.toAiPageInfoDto()
            ?: dataObject?.objectMember("pageInfo")?.toAiPageInfoDto(),
    )
}

private fun JsonObject.toAiConversationDto(): AiConversationDto {
    return AiConversationDto(
        id = stringMember("id"),
        title = stringMember("title"),
        intent = stringMember("intent"),
        type = stringMember("type"),
        createdAt = stringMember("createdAt"),
        updatedAt = stringMember("updatedAt"),
    )
}

private fun JsonObject.toAiConversationMessageDto(): AiConversationMessageDto {
    return AiConversationMessageDto(
        id = stringMember("id"),
        role = stringMember("role"),
        content = stringMember("content"),
        imageUrls = imageUrlList(),
        metadata = get("metadata"),
        draftState = objectMember("draftState")?.toAiDraftStateDto(),
        createdAt = stringMember("createdAt"),
    )
}

private fun JsonObject.toAiPageInfoDto(): AiPageInfoDto {
    return AiPageInfoDto(
        hasMoreBefore = booleanMember("hasMoreBefore"),
        oldestCursor = objectMember("oldestCursor")?.toAiMessageCursorDto(),
    )
}

private fun JsonObject.toAiMessageCursorDto(): AiMessageCursorDto {
    return AiMessageCursorDto(
        createdAt = stringMember("createdAt"),
        id = stringMember("id"),
    )
}

private fun AiMessageCursorDto.toDomain(): AiMessageCursor? {
    val createdAtValue = createdAt?.takeIf { it.isNotBlank() } ?: return null
    val idValue = id?.takeIf { it.isNotBlank() } ?: return null
    return AiMessageCursor(
        createdAt = createdAtValue,
        id = idValue,
    )
}

private fun JsonObject.toAiDraftStateDto(): AiDraftStateDto {
    return AiDraftStateDto(
        draftId = stringMember("draftId"),
        status = stringMember("status"),
        transactionId = stringMember("transactionId"),
        budgetId = stringMember("budgetId"),
        confirmedAt = stringMember("confirmedAt"),
        rejectedAt = stringMember("rejectedAt"),
        updatedAt = stringMember("updatedAt"),
        canConfirm = booleanMember("canConfirm"),
        canReject = booleanMember("canReject"),
    )
}

private fun AiDraftStateDto.toDomain(fallbackDraftId: String?): AiDraftState? {
    val resolvedDraftId = draftId?.takeIf { it.isNotBlank() }
        ?: fallbackDraftId?.takeIf { it.isNotBlank() }
        ?: return null
    val resolvedStatus = status.toDraftStatusOrNull() ?: AiDraftStatus.Unknown
    val allowsActions = resolvedStatus == AiDraftStatus.Pending
    return AiDraftState(
        draftId = resolvedDraftId,
        status = resolvedStatus,
        transactionId = transactionId?.takeIf { it.isNotBlank() },
        budgetId = budgetId?.takeIf { it.isNotBlank() },
        confirmedAt = confirmedAt,
        rejectedAt = rejectedAt,
        updatedAt = updatedAt,
        canConfirm = canConfirm ?: allowsActions,
        canReject = canReject ?: allowsActions,
    )
}

private fun JsonObject.toAiBudgetDraftDto(): AiBudgetDraftDto {
    val budget = objectMember("budget")
    val draft = objectMember("draft")
    val source = budget ?: draft ?: this
    val category = source.objectMember("category")
    val progress = source.objectMember("progress")
        ?: source.objectMember("usage")
        ?: source.objectMember("summary")
    return AiBudgetDraftDto(
        id = source.stringMember("id")
            ?: source.stringMember("draftId")
            ?: source.stringMember("budgetDraftId"),
        budgetId = source.stringMember("budgetId")
            ?: budget?.stringId(),
        name = source.stringMember("name") ?: source.stringMember("title"),
        amount = source.stringMember("amount") ?: source.stringMember("limitAmount"),
        spentAmount = source.stringMember("spentAmount")
            ?: source.stringMember("usedAmount")
            ?: source.stringMember("currentSpent")
            ?: source.stringMember("totalSpent")
            ?: source.stringMember("spendingAmount")
            ?: progress?.stringMember("spentAmount")
            ?: progress?.stringMember("usedAmount")
            ?: progress?.stringMember("currentSpent")
            ?: progress?.stringMember("totalSpent"),
        remainingAmount = source.stringMember("remainingAmount")
            ?: source.stringMember("leftAmount")
            ?: source.stringMember("availableAmount")
            ?: progress?.stringMember("remainingAmount")
            ?: progress?.stringMember("leftAmount")
            ?: progress?.stringMember("availableAmount"),
        progressPercent = source.doubleMember("progressPercent")
            ?: source.doubleMember("usagePercent")
            ?: source.doubleMember("percentUsed")
            ?: source.doubleMember("usedPercentage")
            ?: progress?.doubleMember("progressPercent")
            ?: progress?.doubleMember("usagePercent")
            ?: progress?.doubleMember("percentUsed")
            ?: progress?.doubleMember("usedPercentage")
            ?: progress?.doubleMember("percent"),
        usedPercent = source.doubleMember("usedPercent")
            ?: progress?.doubleMember("usedPercent"),
        currencyCode = source.stringMember("currencyCode"),
        categoryId = source.stringMember("categoryId") ?: category?.stringMember("id"),
        categoryName = source.stringMember("categoryName") ?: category?.stringMember("name"),
        categoryDisplayName = source.stringMember("categoryDisplayName")
            ?: source.stringMember("displayName")
            ?: category?.stringMember("displayName"),
        periodType = source.stringMember("periodType") ?: source.stringMember("period"),
        startDate = source.stringMember("startDate"),
        endDate = source.stringMember("endDate"),
        month = source.intMember("month"),
        year = source.intMember("year"),
        warning = source.stringMember("warning"),
        warnings = source.stringArrayMember("warnings"),
        confidence = source.doubleMember("confidence"),
        needsReview = source.booleanMember("needsReview"),
        autoCreateNextPeriod = source.booleanMember("autoCreateNextPeriod"),
        status = source.stringMember("status"),
        createdAt = source.stringMember("createdAt"),
        updatedAt = source.stringMember("updatedAt"),
    )
}

private fun JsonObject.toAiTransactionDraftDto(): AiTransactionDraftDto {
    val transaction = objectMember("transaction")
    val draft = objectMember("draft")
    val source = transaction ?: draft ?: this
    val locationObject = source.objectMember("location")
        ?: source.objectMember("place")
        ?: objectMember("location")
        ?: objectMember("place")
    return AiTransactionDraftDto(
        id = source.stringMember("id") ?: source.stringMember("draftId") ?: stringMember("draftId"),
        source = source.stringMember("source") ?: stringMember("source"),
        title = source.stringMember("title") ?: source.stringMember("merchantName") ?: source.stringMember("name"),
        merchantName = source.stringMember("merchantName"),
        type = source.stringMember("type") ?: source.stringMember("transactionType"),
        amount = source.stringMember("amount") ?: source.stringMember("totalAmount"),
        currencyCode = source.stringMember("currencyCode"),
        date = source.stringMember("date") ?: source.stringMember("occurredAt") ?: source.stringMember("transactionDate"),
        walletId = source.stringMember("walletId") ?: source.objectMember("wallet")?.stringMember("id"),
        walletName = source.stringMember("walletName") ?: source.objectMember("wallet")?.stringMember("name"),
        categoryId = source.stringMember("categoryId") ?: source.objectMember("category")?.stringMember("id"),
        categoryName = source.stringMember("categoryName") ?: source.objectMember("category")?.stringMember("name"),
        categoryDisplayName = source.stringMember("categoryDisplayName")
            ?: source.stringMember("displayName")
            ?: source.objectMember("category")?.stringMember("displayName"),
        note = source.stringMember("note") ?: source.stringMember("description"),
        uploadId = source.stringMember("uploadId"),
        imageUrl = source.stringMember("imageUrl") ?: source.stringMember("billImageUrl"),
        imageUrls = source.stringArrayMember("imageUrls")
            .ifEmpty { listOfNotNull(source.stringMember("imageUrl") ?: source.stringMember("billImageUrl")) },
        uploadIds = source.stringArrayMember("uploadIds")
            .ifEmpty { listOfNotNull(source.stringMember("uploadId")) },
        items = source.arrayMemberRaw("items")?.mapNotNull { element ->
            element.takeIf { it.isJsonObject }?.asJsonObject?.toAiTransactionDraftItemDto()
        },
        isAiDetection = source.booleanMember("isAiDetection") ?: source.booleanMember("isAiDetected"),
        needsReview = source.booleanMember("needsReview"),
        confidence = source.doubleMember("confidence") ?: doubleMember("confidence"),
        warnings = source.stringArrayMember("warnings").ifEmpty { stringArrayMember("warnings") },
        placeName = source.stringMember("placeName")
            ?: source.stringMember("merchantName")
            ?: locationObject?.stringMember("placeName")
            ?: locationObject?.stringMember("name"),
        address = source.stringMember("address")
            ?: locationObject?.stringMember("address"),
        latitude = source.latitudeMember()
            ?: locationObject?.latitudeMember(),
        longitude = source.longitudeMember()
            ?: locationObject?.longitudeMember(),
        location = locationObject?.toAiTransactionDraftLocationDto(),
    )
}

private fun JsonObject.toAiTransactionDraftLocationDto(): AiTransactionDraftLocationDto {
    return AiTransactionDraftLocationDto(
        placeName = stringMember("placeName") ?: stringMember("name"),
        address = stringMember("address"),
        latitude = latitudeMember(),
        longitude = longitudeMember(),
        externalPlaceId = stringMember("externalPlaceId") ?: stringMember("placeId"),
        provider = stringMember("provider"),
        source = stringMember("source"),
    )
}

private fun JsonObject.toAiTransactionDraftItemDto(): AiTransactionDraftItemDto {
    return AiTransactionDraftItemDto(
        name = stringMember("name") ?: stringMember("title"),
        quantity = stringMember("quantity") ?: stringMember("qty"),
        unitPrice = stringMember("unitPrice") ?: stringMember("price"),
        amount = stringMember("amount") ?: stringMember("totalAmount"),
        categoryId = stringMember("categoryId") ?: objectMember("category")?.stringMember("id"),
        categoryName = stringMember("categoryName") ?: objectMember("category")?.stringMember("name"),
        categoryDisplayName = stringMember("categoryDisplayName")
            ?: stringMember("displayName")
            ?: objectMember("category")?.stringMember("displayName"),
        isAiDetection = booleanMember("isAiDetection") ?: booleanMember("isAiDetected"),
        isAutoGenerated = booleanMember("isAutoGenerated"),
    )
}

private fun JsonElement?.suggestedOptions(): List<AiSuggestedOption> {
    val root = this?.takeIf { it.isJsonObject }?.asJsonObject ?: return emptyList()
    val array = root.arrayMemberRaw("suggestedOptions")
        ?: root.arrayMemberRaw("suggestions")
        ?: root.arrayMemberRaw("options")
        ?: root.objectMember("pendingAction")?.arrayMemberRaw("suggestedOptions")
        ?: root.objectMember("pendingAction")?.arrayMemberRaw("options")
        ?: return emptyList()
    return array.mapIndexedNotNull { index, element ->
        when {
            element.isJsonObject -> element.asJsonObject.toAiSuggestedOption(index)
            element.isJsonPrimitive -> {
                val name = runCatching { element.asString }.getOrNull()
                    ?.trim()
                    ?.takeIf { it.isNotEmpty() }
                    ?: return@mapIndexedNotNull null
                AiSuggestedOption(
                    id = name,
                    name = name,
                    type = null,
                    kind = null,
                )
            }
            else -> null
        }
    }
}

private fun JsonObject.toAiSuggestedOption(index: Int): AiSuggestedOption? {
    val name = stringMember("displayName")
        ?: stringMember("categoryDisplayName")
        ?: stringMember("name")
        ?: stringMember("label")
        ?: stringMember("title")
        ?: stringMember("value")
        ?: return null
    return AiSuggestedOption(
        id = stringMember("id") ?: stringMember("key") ?: "$index-$name",
        name = name,
        type = stringMember("type"),
        kind = stringMember("kind"),
    )
}

private fun JsonElement?.reportCards(): List<AiReportCard> {
    val root = this?.takeIf { it.isJsonObject }?.asJsonObject ?: return emptyList()
    val array = root.arrayMemberRaw("cards")
        ?: root.arrayMemberRaw("reportCards")
        ?: root.arrayMemberRaw("summaryCards")
        ?: root.objectMember("reportData")?.arrayMemberRaw("cards")
        ?: root.objectMember("reportData")?.arrayMemberRaw("summaryCards")
        ?: root.objectMember("report")?.arrayMemberRaw("cards")
        ?: return emptyList()
    return array.mapIndexedNotNull { index, element ->
        element
            .takeIf { it.isJsonObject }
            ?.asJsonObject
            ?.toAiReportCard(index)
    }
}

private fun JsonObject.toAiReportCard(index: Int): AiReportCard? {
    val title = stringMember("title")
        ?: stringMember("label")
        ?: stringMember("name")
        ?: return null
    return AiReportCard(
        id = stringMember("id") ?: stringMember("key") ?: "$index-$title",
        title = title,
        value = stringMember("value")
            ?: stringMember("amount")
            ?: stringMember("total")
            ?: stringMember("formattedValue"),
        subtitle = stringMember("subtitle")
            ?: stringMember("description")
            ?: stringMember("period"),
        trend = stringMember("trend")
            ?: stringMember("change")
            ?: stringMember("delta"),
    )
}

private fun JsonElement?.explicitDraftStatus(): AiDraftStatus? {
    val root = this?.takeIf { it.isJsonObject }?.asJsonObject ?: return null
    val raw = root.stringMember("status")
        ?: root.stringMember("draftStatus")
        ?: root.stringMember("transactionDraftStatus")
        ?: root.objectMember("draft")?.stringMember("status")
        ?: root.objectMember("aiDraft")?.stringMember("status")
        ?: root.objectMember("draftTransaction")?.stringMember("status")
        ?: root.objectMember("transactionDraft")?.stringMember("status")
        ?: root.objectMember("draftBudget")?.stringMember("status")
        ?: root.objectMember("budgetDraft")?.stringMember("status")
        ?: root.objectMember("transaction")?.stringMember("status")
        ?: root.objectMember("budget")?.stringMember("status")
    return raw.toDraftStatusOrNull()
        ?: root.stringMember("transactionId")?.let { AiDraftStatus.Confirmed }
        ?: root.objectMember("transaction")?.stringId()?.let { AiDraftStatus.Confirmed }
        ?: root.stringMember("budgetId")?.let { AiDraftStatus.Confirmed }
        ?: root.objectMember("budget")?.stringId()?.let { AiDraftStatus.Confirmed }
}

private fun String?.toDraftStatusOrNull(): AiDraftStatus? {
    return when (this?.trim()?.lowercase()) {
        "pending",
        "draft",
        "needs_review",
        "needsreview",
        "requires_confirmation",
        "requiresconfirmation",
        -> AiDraftStatus.Pending
        "confirmed",
        "saved",
        "created",
        "completed",
        "approved",
        "accepted",
        -> AiDraftStatus.Confirmed
        "rejected",
        "discarded",
        "cancelled",
        "canceled",
        "declined",
        -> AiDraftStatus.Rejected
        "expired" -> AiDraftStatus.Expired
        "failed",
        "error",
        -> AiDraftStatus.Failed
        "unknown" -> AiDraftStatus.Unknown
        else -> null
    }
}

private fun synthesizedDraftState(
    draftId: String?,
    status: AiDraftStatus,
    hasDraft: Boolean,
    budgetId: String? = null,
): AiDraftState? {
    val resolvedDraftId = draftId?.takeIf { it.isNotBlank() } ?: return null
    if (!hasDraft) return null
    return status.toLegacyDraftState(draftId = resolvedDraftId)
        ?.copy(budgetId = budgetId?.takeIf { it.isNotBlank() })
}

private fun AiDraftStatus.toLegacyDraftState(draftId: String?): AiDraftState? {
    val resolvedDraftId = draftId?.takeIf { it.isNotBlank() } ?: return null
    val allowsActions = this == AiDraftStatus.Pending
    return AiDraftState(
        draftId = resolvedDraftId,
        status = this,
        transactionId = null,
        budgetId = null,
        confirmedAt = null,
        rejectedAt = null,
        updatedAt = null,
        canConfirm = allowsActions,
        canReject = allowsActions,
    )
}

private fun String?.handledStatusOrNull(): AiDraftStatus? {
    val normalized = this
        ?.trim()
        ?.normalizeForStatus()
        ?.takeIf { it.isNotEmpty() }
        ?: return null
    return when {
        normalized.contains("đã từ chối") ||
            normalized.contains("da tu choi") ||
            normalized.contains("rejected") ||
            normalized.contains("discarded") ||
            normalized.contains("declined") -> AiDraftStatus.Rejected
        normalized.contains("đã lưu") ||
            normalized.contains("da luu") ||
            normalized.contains("đã xác nhận") ||
            normalized.contains("da xac nhan") ||
            normalized.contains("đã tạo giao dịch") ||
            normalized.contains("da tao giao dich") ||
            normalized.contains("transaction created") ||
            normalized.contains("draft confirmed") ||
            normalized.contains("saved") -> AiDraftStatus.Confirmed
        else -> null
    }
}

private fun String.normalizeForStatus(): String {
    return Normalizer.normalize(this, Normalizer.Form.NFD)
        .replace(DiacriticRegex, "")
        .replace('đ', 'd')
        .replace('Đ', 'd')
        .lowercase()
}

private fun draftStatus(
    requiresConfirmation: Boolean?,
    explicitStatus: AiDraftStatus?,
    hasDraft: Boolean,
): AiDraftStatus {
    return when {
        explicitStatus != null -> explicitStatus
        !hasDraft -> AiDraftStatus.Pending
        requiresConfirmation == false -> AiDraftStatus.Confirmed
        else -> AiDraftStatus.Pending
    }
}

private fun JsonElement.normalizedObject(): JsonObject {
    return takeIf { it.isJsonObject }?.asJsonObject ?: JsonObject()
}

private fun JsonObject.objectMember(name: String): JsonObject? {
    return get(name)?.takeIf { it.isJsonObject }?.asJsonObject
}

private fun JsonObject.draftObject(): JsonObject? {
    return objectMember("draftTransaction")
        ?: objectMember("transactionDraft")
        ?: objectMember("draft_transaction")
        ?: objectMember("draft")
        ?: objectMember("aiDraft")
        ?: objectMember("transaction")?.takeIf { transaction ->
            transaction.stringMember("amount") != null ||
                transaction.stringMember("totalAmount") != null ||
                transaction.stringMember("transactionType") != null
        }
}

private fun JsonObject.looksLikeTransactionDraft(): Boolean {
    return stringMember("transactionDate") != null ||
        stringMember("occurredAt") != null ||
        stringMember("totalAmount") != null ||
        stringMember("merchantName") != null ||
        stringMember("walletId") != null ||
        (
            stringMember("amount") != null &&
                (
                    stringMember("title") != null ||
                        stringMember("name") != null ||
                        stringMember("type") != null ||
                        stringMember("categoryId") != null
                    )
            ) ||
        arrayMemberRaw("items") != null
}

private fun JsonObject.looksLikePendingClarification(): Boolean {
    val kind = stringMember("kind")?.lowercase()
    val pendingAction = objectMember("pendingAction")
    val pendingActionType = pendingAction?.stringMember("type")?.lowercase()
    return kind == "pending_clarification" ||
        kind == "clarification" ||
        pendingAction?.arrayMemberRaw("missingFields") != null ||
        pendingActionType?.contains("clarification") == true ||
        pendingActionType?.contains("complete_transaction_draft") == true ||
        pendingActionType?.contains("complete_budget_draft") == true
}

private fun JsonObject.budgetDraftObject(): JsonObject? {
    return objectMember("draftBudget")
        ?: objectMember("budgetDraft")
        ?: objectMember("budget_draft")
        ?: objectMember("aiBudgetDraft")
        ?: objectMember("draft")?.takeIf { draft ->
            draft.stringMember("periodType") != null ||
                draft.stringMember("startDate") != null ||
                draft.stringMember("endDate") != null ||
                draft.objectMember("budget") != null
        }
        ?: objectMember("budget")?.takeIf { budget ->
            budget.stringMember("amount") != null ||
                budget.stringMember("period") != null ||
                budget.stringMember("periodType") != null
        }
}

private fun JsonObject.looksLikeBudgetDraft(): Boolean {
    return stringMember("periodType") != null ||
        stringMember("startDate") != null ||
        stringMember("endDate") != null ||
        stringMember("limitAmount") != null ||
        (
            stringMember("amount") != null &&
                (
                    stringMember("name") != null ||
                        stringMember("categoryId") != null ||
                        stringMember("currencyCode") != null
                    )
            ) ||
        stringMember("budgetId") != null
}

private fun JsonObject.arrayMemberRaw(name: String) = get(name)?.takeIf { it.isJsonArray }?.asJsonArray

private fun JsonObject.latitudeMember(): Double? {
    return doubleMember("latitude")
        ?: doubleMember("lat")
        ?: objectMember("coordinates")?.let { coordinates ->
            coordinates.doubleMember("latitude") ?: coordinates.doubleMember("lat")
        }
}

private fun JsonObject.longitudeMember(): Double? {
    return doubleMember("longitude")
        ?: doubleMember("lng")
        ?: objectMember("coordinates")?.let { coordinates ->
            coordinates.doubleMember("longitude") ?: coordinates.doubleMember("lng")
        }
}

private fun JsonObject?.imageUrlList(): List<String> {
    val source = this ?: return emptyList()
    return source.stringArrayMember("imageUrls")
        .ifEmpty { source.stringArrayMember("images") }
        .ifEmpty { source.attachmentUrlList("uploads") }
        .ifEmpty { source.attachmentUrlList("attachments") }
        .ifEmpty { source.attachmentUrlList("files") }
        .ifEmpty {
            listOfNotNull(
                source.stringMember("imageUrl")
                    ?: source.stringMember("billImageUrl")
                    ?: source.stringMember("url")
                    ?: source.stringMember("publicUrl")
                    ?: source.objectMember("upload")?.stringMember("url")
                    ?: source.objectMember("upload")?.stringMember("publicUrl")
                    ?: source.objectMember("file")?.stringMember("url")
                    ?: source.objectMember("file")?.stringMember("publicUrl")
            )
        }
        .distinct()
}

private fun JsonObject.attachmentUrlList(name: String): List<String> {
    return arrayMemberRaw(name)
        ?.mapNotNull { element ->
            when {
                element.isJsonPrimitive -> runCatching { element.asString }.getOrNull()
                element.isJsonObject -> {
                    val item = element.asJsonObject
                    item.stringMember("url")
                        ?: item.stringMember("publicUrl")
                        ?: item.stringMember("imageUrl")
                        ?: item.stringMember("billImageUrl")
                }
                else -> null
            }?.trim()?.takeIf { it.isNotEmpty() }
        }
        .orEmpty()
}

private fun JsonObject.stringMember(name: String): String? {
    val member = get(name) ?: return null
    return runCatching { member.asString }.getOrNull()?.trim()?.takeIf { it.isNotEmpty() }
}

private fun JsonObject.stringId(): String? {
    return stringMember("id")
        ?: stringMember("_id")
        ?: stringMember("uuid")
        ?: stringMember("transactionId")
}

private fun JsonObject.booleanMember(name: String): Boolean? {
    val member = get(name) ?: return null
    return runCatching { member.asBoolean }.getOrNull()
}

private fun JsonObject.doubleMember(name: String): Double? {
    val member = get(name) ?: return null
    return runCatching { member.asDouble }.getOrNull()
}

private fun JsonObject.intMember(name: String): Int? {
    val member = get(name) ?: return null
    return runCatching { member.asInt }.getOrNull()
}

private fun JsonObject.longMember(name: String): Long? {
    val member = get(name) ?: return null
    return runCatching { member.asLong }.getOrNull()
}

private fun JsonObject.stringArrayMember(name: String): List<String> {
    return get(name)
        ?.takeIf { it.isJsonArray }
        ?.asJsonArray
        ?.mapNotNull { element -> runCatching { element.asString }.getOrNull()?.trim()?.takeIf { it.isNotEmpty() } }
        .orEmpty()
}

private fun calculateBudgetProgressPercent(
    amount: String,
    spentAmount: String,
    explicitPercent: Double?,
): Double {
    explicitPercent
        ?.takeIf { it.isFinite() }
        ?.let { return it.coerceAtLeast(0.0) }

    val amountValue = amount.toBigDecimalOrNullSafe()?.takeIf { it > BigDecimal.ZERO } ?: return 0.0
    val spentValue = spentAmount.toBigDecimalOrNullSafe() ?: BigDecimal.ZERO
    return spentValue
        .multiply(BigDecimal(100))
        .divide(amountValue, 2, RoundingMode.HALF_UP)
        .toDouble()
        .coerceAtLeast(0.0)
}

private fun calculateBudgetRemainingAmount(amount: String, spentAmount: String): String? {
    val amountValue = amount.toBigDecimalOrNullSafe() ?: return null
    val spentValue = spentAmount.toBigDecimalOrNullSafe() ?: BigDecimal.ZERO
    return amountValue
        .subtract(spentValue)
        .coerceAtLeast(BigDecimal.ZERO)
        .stripTrailingZeros()
        .toPlainString()
}

private fun String?.toBigDecimalOrNullSafe(): BigDecimal? {
    return this?.trim()?.takeIf { it.isNotEmpty() }?.let {
        runCatching { BigDecimal(it) }.getOrNull()
    }
}

private fun String?.takeIfNotBlank(): String? {
    return this?.trim()?.takeIf { it.isNotEmpty() }
}

private val DiacriticRegex = "\\p{Mn}+".toRegex()

private fun buildDisplayPeriod(
    periodType: String?,
    startDate: String?,
    endDate: String?,
    month: Int?,
    year: Int?,
): String {
    if (!startDate.isNullOrBlank() && !endDate.isNullOrBlank()) {
        return "$startDate - $endDate"
    }
    if (month != null && year != null) {
        return "Month $month/$year"
    }
    return periodType?.takeIf { it.isNotBlank() } ?: "This period"
}
