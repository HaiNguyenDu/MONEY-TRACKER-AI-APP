package com.example.moneytrackerai.feature.ai_chat.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.moneytrackerai.feature.ai_chat.domain.model.AiDraftState
import com.example.moneytrackerai.feature.ai_chat.domain.model.AiDraftStatus
import javax.inject.Inject
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class AiDraftStateLocalDataSource @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) {

    suspend fun getDraftStates(): Map<String, AiDraftState> {
        return dataStore.data.map { preferences ->
            preferences[DRAFT_STATES_KEY].orEmpty().toDraftStateMap()
        }.first()
    }

    suspend fun saveDraftState(state: AiDraftState) {
        dataStore.edit { preferences ->
            val current = preferences[DRAFT_STATES_KEY].orEmpty().toDraftStateMap().toMutableMap()
            current[state.draftId] = state
            preferences[DRAFT_STATES_KEY] = current.values
                .toList()
                .takeLast(MaxCachedDraftStates)
                .joinToString(separator = "\n") { it.serialize() }
        }
    }

    private companion object {
        const val MaxCachedDraftStates = 200
        val DRAFT_STATES_KEY = stringPreferencesKey("ai_chat_local_draft_states")
    }
}

private fun String.toDraftStateMap(): Map<String, AiDraftState> {
    return lineSequence()
        .mapNotNull { line -> line.deserializeDraftState() }
        .associateBy { it.draftId }
}

private fun AiDraftState.serialize(): String {
    return listOf(
        draftId,
        status.name,
        transactionId.orEmpty(),
        budgetId.orEmpty(),
        confirmedAt.orEmpty(),
        rejectedAt.orEmpty(),
        updatedAt.orEmpty(),
        canConfirm.toString(),
        canReject.toString(),
    ).joinToString(separator = "|")
}

private fun String.deserializeDraftState(): AiDraftState? {
    val parts = split("|")
    val draftId = parts.getOrNull(0)?.takeIf { it.isNotBlank() } ?: return null
    val status = runCatching {
        AiDraftStatus.valueOf(parts.getOrNull(1).orEmpty())
    }.getOrDefault(AiDraftStatus.Unknown)
    val hasBudgetColumn = parts.size >= 9
    return AiDraftState(
        draftId = draftId,
        status = status,
        transactionId = parts.getOrNull(2)?.takeIf { it.isNotBlank() },
        budgetId = if (hasBudgetColumn) parts.getOrNull(3)?.takeIf { it.isNotBlank() } else null,
        confirmedAt = parts.getOrNull(if (hasBudgetColumn) 4 else 3)?.takeIf { it.isNotBlank() },
        rejectedAt = parts.getOrNull(if (hasBudgetColumn) 5 else 4)?.takeIf { it.isNotBlank() },
        updatedAt = parts.getOrNull(if (hasBudgetColumn) 6 else 5)?.takeIf { it.isNotBlank() },
        canConfirm = parts.getOrNull(if (hasBudgetColumn) 7 else 6)?.toBooleanStrictOrNull() ?: false,
        canReject = parts.getOrNull(if (hasBudgetColumn) 8 else 7)?.toBooleanStrictOrNull() ?: false,
    )
}
