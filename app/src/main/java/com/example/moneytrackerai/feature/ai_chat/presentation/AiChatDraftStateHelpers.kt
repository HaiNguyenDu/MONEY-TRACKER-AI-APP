package com.example.moneytrackerai.feature.ai_chat.presentation

import com.example.moneytrackerai.feature.ai_chat.domain.model.AiDraftState
import com.example.moneytrackerai.feature.ai_chat.domain.model.AiDraftStatus

internal fun AiDraftState.toUiModel(): AiDraftStateUiModel {
    return AiDraftStateUiModel(
        draftId = draftId,
        status = status.toUiModel(),
        transactionId = transactionId,
        budgetId = budgetId,
        confirmedAt = confirmedAt,
        rejectedAt = rejectedAt,
        updatedAt = updatedAt,
        canConfirm = canConfirm,
        canReject = canReject,
    )
}

internal fun AiDraftStateUiModel.toDomain(): AiDraftState {
    return AiDraftState(
        draftId = draftId,
        status = status.toDomain(),
        transactionId = transactionId,
        budgetId = budgetId,
        confirmedAt = confirmedAt,
        rejectedAt = rejectedAt,
        updatedAt = updatedAt,
        canConfirm = canConfirm,
        canReject = canReject,
    )
}

internal fun AiDraftState.asBudgetLocalState(): AiDraftState {
    return copy(draftId = "$BudgetDraftLocalPrefix$draftId")
}

internal fun List<AiChatMessageUiModel>.applyLocalDraftStates(
    localDraftStates: Map<String, AiDraftState>,
): List<AiChatMessageUiModel> {
    if (localDraftStates.isEmpty()) return this
    return map { message ->
        val draftId = message.draftId ?: message.draftState?.draftId
        val localState = draftId?.let {
            localDraftStates[message.localDraftStateKey(it)] ?: localDraftStates[it]
        } ?: return@map message
        val localUiState = localState.toUiModel()
            .let { state ->
                if (state.draftId.startsWith(BudgetDraftLocalPrefix)) {
                    state.copy(draftId = state.draftId.removePrefix(BudgetDraftLocalPrefix))
                } else {
                    state
                }
            }
        if (localUiState.status == AiDraftStatusUiModel.Pending) return@map message
        val currentState = message.draftState
        if (currentState != null && currentState.status != AiDraftStatusUiModel.Pending) return@map message
        message.copy(
            status = localUiState.status,
            draftState = localUiState,
        )
    }
}

internal fun List<AiChatMessageUiModel>.draftIdsWithStatus(status: AiDraftStatusUiModel): Set<String> {
    return mapNotNull { message ->
        if (message.type == AiChatMessageUiType.BudgetDraft) return@mapNotNull null
        val state = message.draftState ?: return@mapNotNull null
        state.draftId.takeIf { state.status == status && it.isNotBlank() }
    }.toSet()
}

internal fun List<AiChatMessageUiModel>.budgetDraftIdsWithStatus(status: AiDraftStatusUiModel): Set<String> {
    return mapNotNull { message ->
        if (message.type != AiChatMessageUiType.BudgetDraft) return@mapNotNull null
        val state = message.draftState ?: return@mapNotNull null
        state.draftId.takeIf { state.status == status && it.isNotBlank() }
    }.toSet()
}

internal fun List<AiChatMessageUiModel>.firstDraftState(draftId: String): AiDraftStateUiModel? {
    return asReversed().firstNotNullOfOrNull { message ->
        if (message.type == AiChatMessageUiType.BudgetDraft) {
            null
        } else {
            message.draftState?.takeIf { it.draftId == draftId }
        }
    }
}

internal fun List<AiChatMessageUiModel>.firstBudgetDraftState(draftId: String): AiDraftStateUiModel? {
    return asReversed().firstNotNullOfOrNull { message ->
        if (message.type != AiChatMessageUiType.BudgetDraft) {
            null
        } else {
            message.draftState?.takeIf { it.draftId == draftId }
        }
    }
}

internal fun List<AiChatMessageUiModel>.updateDraftState(
    draftId: String,
    newState: AiDraftStateUiModel,
): List<AiChatMessageUiModel> {
    return map { message ->
        if (message.draftId == draftId || message.draftState?.draftId == draftId) {
            message.copy(
                status = newState.status,
                draftState = newState,
            )
        } else {
            message
        }
    }
}

private fun AiChatMessageUiModel.localDraftStateKey(draftId: String): String {
    return if (type == AiChatMessageUiType.BudgetDraft) {
        "$BudgetDraftLocalPrefix$draftId"
    } else {
        draftId
    }
}

private fun AiDraftStatusUiModel.toDomain(): AiDraftStatus {
    return when (this) {
        AiDraftStatusUiModel.Pending -> AiDraftStatus.Pending
        AiDraftStatusUiModel.Confirmed -> AiDraftStatus.Confirmed
        AiDraftStatusUiModel.Rejected -> AiDraftStatus.Rejected
        AiDraftStatusUiModel.Expired -> AiDraftStatus.Expired
        AiDraftStatusUiModel.Failed -> AiDraftStatus.Failed
        AiDraftStatusUiModel.Unknown -> AiDraftStatus.Unknown
    }
}

private const val BudgetDraftLocalPrefix = "budget:"
