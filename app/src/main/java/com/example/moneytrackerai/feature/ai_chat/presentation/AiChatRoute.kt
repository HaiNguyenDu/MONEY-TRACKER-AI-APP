package com.example.moneytrackerai.feature.ai_chat.presentation

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.common.notification.AppNotification
import com.example.moneytrackerai.core.common.notification.AppNotificationType
import com.example.moneytrackerai.feature.ai_chat.presentation.component.VoiceInputBottomSheet
import com.example.moneytrackerai.feature.ai_chat.presentation.voice.VoiceInputEffect
import com.example.moneytrackerai.feature.ai_chat.presentation.voice.VoiceInputEvent
import com.example.moneytrackerai.feature.ai_chat.presentation.voice.VoiceInputViewModel

@Composable
fun AiChatRoute(
    pendingImageUri: String?,
    editedTransactionDraftResult: String? = null,
    editedBudgetDraftResult: String? = null,
    onBackClick: () -> Unit,
    onOpenImagePicker: () -> Unit,
    onNavigateToTransactionDetail: (String) -> Unit,
    onNavigateToBudgetDetail: (String) -> Unit,
    onNavigateToTransactionDraftEdit: (String) -> Unit,
    onNavigateToBudgetDraftEdit: (String) -> Unit,
    onTransactionDraftEditResultConsumed: () -> Unit = {},
    onBudgetDraftEditResultConsumed: () -> Unit = {},
    onShowNotification: (AppNotification) -> Unit,
    viewModel: AiChatViewModel = hiltViewModel(),
    voiceInputViewModel: VoiceInputViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val voiceInputState by voiceInputViewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var showVoiceInput by rememberSaveable { mutableStateOf(false) }
    var microphonePermissionRequested by rememberSaveable { mutableStateOf(false) }
    val microphonePermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        val permanentlyDenied = !granted &&
            microphonePermissionRequested &&
            !context.shouldShowRecordAudioRationale()
        voiceInputViewModel.onEvent(
            VoiceInputEvent.PermissionResult(
                granted = granted,
                permanentlyDenied = permanentlyDenied,
            )
        )
    }

    LaunchedEffect(pendingImageUri) {
        pendingImageUri
            ?.takeIf { it.isNotBlank() }
            ?.let { viewModel.onEvent(AiChatUiEvent.PendingBillImageReceived(it)) }
    }

    LaunchedEffect(editedTransactionDraftResult) {
        editedTransactionDraftResult
            ?.substringBefore(DraftEditResultSeparator)
            ?.takeIf { it.isNotBlank() }
            ?.let { draftId ->
                viewModel.onEvent(AiChatUiEvent.OnTransactionDraftEditReturned(draftId))
                onTransactionDraftEditResultConsumed()
            }
    }

    LaunchedEffect(editedBudgetDraftResult) {
        editedBudgetDraftResult
            ?.substringBefore(DraftEditResultSeparator)
            ?.takeIf { it.isNotBlank() }
            ?.let { draftId ->
                viewModel.onEvent(AiChatUiEvent.OnBudgetDraftEditReturned(draftId))
                onBudgetDraftEditResultConsumed()
            }
    }

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                AiChatUiEffect.NavigateBack -> onBackClick()
                AiChatUiEffect.OpenImagePicker -> onOpenImagePicker()
                AiChatUiEffect.OpenVoiceInput -> {
                    showVoiceInput = true
                    voiceInputViewModel.onEvent(
                        VoiceInputEvent.PermissionSnapshot(
                            granted = context.hasRecordAudioPermission(),
                            permanentlyDenied = microphonePermissionRequested &&
                                !context.hasRecordAudioPermission() &&
                                !context.shouldShowRecordAudioRationale(),
                        )
                    )
                }
                is AiChatUiEffect.NavigateToTransactionDetail -> {
                    onNavigateToTransactionDetail(effect.transactionId)
                }
                is AiChatUiEffect.NavigateToBudgetDetail -> {
                    onNavigateToBudgetDetail(effect.budgetId)
                }
                is AiChatUiEffect.NavigateToTransactionDraftEdit -> {
                    onNavigateToTransactionDraftEdit(effect.draftId)
                }
                is AiChatUiEffect.NavigateToBudgetDraftEdit -> {
                    onNavigateToBudgetDraftEdit(effect.draftId)
                }
                is AiChatUiEffect.ShowMessage -> {
                    onShowNotification(
                        AppNotification(
                            type = effect.type,
                            title = context.getNotificationTitle(effect.type),
                            message = context.getString(effect.message.stringResId),
                        )
                    )
                }
            }
        }
    }

    LaunchedEffect(voiceInputViewModel) {
        voiceInputViewModel.effect.collect { effect ->
            when (effect) {
                is VoiceInputEffect.InsertTextToChatInput -> {
                    viewModel.onEvent(AiChatUiEvent.OnVoiceTextRecognized(effect.text))
                }
                VoiceInputEffect.RequestMicrophonePermission -> {
                    microphonePermissionRequested = true
                    microphonePermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                }
                VoiceInputEffect.OpenAppSettings -> {
                    context.openAppSettings()
                }
                VoiceInputEffect.Dismiss -> {
                    showVoiceInput = false
                }
                is VoiceInputEffect.ShowSnackbar -> {
                    onShowNotification(
                        AppNotification(
                            type = AppNotificationType.Info,
                            title = context.getNotificationTitle(AppNotificationType.Info),
                            message = effect.message,
                        )
                    )
                }
            }
        }
    }

    AiChatScreen(
        uiState = uiState,
        onEvent = viewModel::onEvent,
    )

    VoiceInputBottomSheet(
        visible = showVoiceInput,
        state = voiceInputState,
        onEvent = voiceInputViewModel::onEvent,
        onDismiss = {
            voiceInputViewModel.onEvent(VoiceInputEvent.Cancel)
            showVoiceInput = false
        },
    )
}

private fun android.content.Context.getNotificationTitle(type: AppNotificationType): String {
    val titleRes = when (type) {
        AppNotificationType.Success -> R.string.notification_success_title
        AppNotificationType.Error -> R.string.notification_error_title
        AppNotificationType.Warning -> R.string.notification_warning_title
        AppNotificationType.Info -> R.string.notification_info_title
    }
    return getString(titleRes)
}

private const val DraftEditResultSeparator = ":"

private fun Context.hasRecordAudioPermission(): Boolean {
    return ContextCompat.checkSelfPermission(
        this,
        Manifest.permission.RECORD_AUDIO,
    ) == PackageManager.PERMISSION_GRANTED
}

private fun Context.shouldShowRecordAudioRationale(): Boolean {
    val activity = findActivity() ?: return false
    return ActivityCompat.shouldShowRequestPermissionRationale(
        activity,
        Manifest.permission.RECORD_AUDIO,
    )
}

private fun Context.openAppSettings() {
    val intent = Intent(
        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        Uri.fromParts("package", packageName, null),
    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    startActivity(intent)
}

private tailrec fun Context.findActivity(): Activity? {
    return when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }
}
