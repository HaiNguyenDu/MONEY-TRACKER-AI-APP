package com.example.moneytrackerai.feature.ai_chat.presentation

data class AiChatUiState(
    val conversationId: String? = null,
    val messages: List<AiChatMessageUiModel> = emptyList(),
    val inputText: String = "",
    val isRestoringHistory: Boolean = false,
    val isSending: Boolean = false,
    val isUploadingBill: Boolean = false,
    val isLoadingOlderMessages: Boolean = false,
    val hasMoreBefore: Boolean = false,
    val oldestCursorCreatedAt: String? = null,
    val oldestCursorId: String? = null,
    val lastPrependedCount: Int = 0,
    val scrollToBottomRequest: Int = 0,
    val suggestions: List<String> = emptyList(),
    val errorMessage: String? = null,
    val pendingConfirmDraftId: String? = null,
    val confirmingDraftIds: Set<String> = emptySet(),
    val rejectingDraftIds: Set<String> = emptySet(),
    val rejectedDraftIds: Set<String> = emptySet(),
    val confirmedDraftIds: Set<String> = emptySet(),
    val confirmingBudgetDraftIds: Set<String> = emptySet(),
    val rejectingBudgetDraftIds: Set<String> = emptySet(),
    val rejectedBudgetDraftIds: Set<String> = emptySet(),
    val confirmedBudgetDraftIds: Set<String> = emptySet(),
)

fun appendVoiceTextToChatInput(
    currentInput: String,
    recognizedText: String,
): String {
    val text = recognizedText.trim()
    if (text.isBlank()) return currentInput
    val current = currentInput.trim()
    return if (current.isBlank()) {
        text
    } else {
        "$current $text"
    }
}

data class AiChatMessageUiModel(
    val id: String,
    val role: AiChatMessageUiRole,
    val text: String,
    val createdAtText: String,
    val type: AiChatMessageUiType,
    val draftId: String? = null,
    val draftTransaction: AiTransactionDraftUiModel? = null,
    val draftBudget: AiBudgetDraftUiModel? = null,
    val suggestedOptions: List<AiSuggestedOptionUiModel> = emptyList(),
    val reportCards: List<AiReportCardUiModel> = emptyList(),
    val requiresConfirmation: Boolean = false,
    val status: AiDraftStatusUiModel = AiDraftStatusUiModel.Pending,
    val draftState: AiDraftStateUiModel? = null,
    val warnings: List<String> = emptyList(),
    val localImageUri: String? = null,
    val remoteImageUrl: String? = null,
    val uploadId: String? = null,
    val uploadStatus: UploadStatusUiModel? = null,
    val progressStep: AiChatProgressStepUiModel? = null,
    val errorTitle: String? = null,
    val errorCanRetry: Boolean = false,
    val retryAction: AiRetryActionUiModel? = null,
)

data class AiDraftStateUiModel(
    val draftId: String,
    val status: AiDraftStatusUiModel,
    val transactionId: String?,
    val budgetId: String?,
    val confirmedAt: String?,
    val rejectedAt: String?,
    val updatedAt: String?,
    val canConfirm: Boolean,
    val canReject: Boolean,
)

data class AiBudgetDraftUiModel(
    val id: String,
    val name: String,
    val amount: String,
    val spentAmount: String,
    val remainingAmount: String?,
    val amountText: String,
    val spentAmountText: String,
    val remainingAmountText: String?,
    val progressPercent: Double,
    val progressText: String,
    val currencyCode: String,
    val categoryId: String?,
    val categoryName: String?,
    val categoryDisplayName: String?,
    val periodType: String?,
    val startDate: String?,
    val endDate: String?,
    val displayPeriod: String,
    val confidence: Double?,
    val needsReview: Boolean,
    val warnings: List<String>,
    val budgetId: String?,
)

data class AiSuggestedOptionUiModel(
    val id: String,
    val name: String,
    val type: String?,
    val kind: String?,
)

data class AiReportCardUiModel(
    val id: String,
    val title: String,
    val value: String?,
    val subtitle: String?,
    val trend: String?,
)

data class AiTransactionDraftUiModel(
    val id: String?,
    val title: String,
    val merchantName: String?,
    val type: String,
    val amount: String,
    val amountText: String,
    val currencyCode: String,
    val dateText: String?,
    val walletId: String?,
    val walletName: String?,
    val categoryId: String?,
    val categoryName: String?,
    val categoryDisplayName: String?,
    val note: String?,
    val imageUrls: List<String>,
    val itemCount: Int,
    val itemsTotalText: String?,
    val items: List<AiTransactionDraftItemUiModel>,
    val needsReview: Boolean,
    val confidence: Double?,
    val placeName: String?,
    val address: String?,
    val source: String?,
    val uploadId: String?,
    val imageUrl: String?,
    val location: AiTransactionDraftLocationUiModel?,
)

data class AiTransactionDraftItemUiModel(
    val name: String,
    val amountText: String?,
)

data class AiTransactionDraftLocationUiModel(
    val placeName: String?,
    val address: String?,
    val latitude: Double?,
    val longitude: Double?,
    val externalPlaceId: String? = null,
    val provider: String? = null,
    val source: TransactionLocationSourceUi? = null,
)

val AiTransactionDraftUiModel.hasLocation: Boolean
    get() = !placeName.isNullOrBlank() ||
        !address.isNullOrBlank() ||
        location?.hasValidCoordinates() == true

enum class TransactionLocationSourceUi {
    MANUAL_SEARCH,
    AI_TEXT_EXTRACTED,
    BILL_EXTRACTED,
    CURRENT_LOCATION,
    MANUAL_PICK,
    MERCHANT_INFERRED,
    UNKNOWN,
}

data class TransactionDraftLocationVisibility(
    val showCollapsedLine: Boolean,
    val showExpandedSection: Boolean,
    val showMapPreview: Boolean,
)

fun AiTransactionDraftLocationUiModel.hasValidCoordinates(): Boolean {
    return latitude != null &&
        longitude != null &&
        latitude in -90.0..90.0 &&
        longitude in -180.0..180.0
}

fun TransactionLocationSourceUi?.displayLabel(): String {
    return when (this) {
        TransactionLocationSourceUi.MANUAL_SEARCH -> "Selected manually"
        TransactionLocationSourceUi.AI_TEXT_EXTRACTED -> "From AI message"
        TransactionLocationSourceUi.BILL_EXTRACTED -> "From bill"
        TransactionLocationSourceUi.CURRENT_LOCATION -> "Current location"
        TransactionLocationSourceUi.MANUAL_PICK -> "Picked on map"
        TransactionLocationSourceUi.MERCHANT_INFERRED -> "Merchant inferred"
        TransactionLocationSourceUi.UNKNOWN,
        null,
            -> "Location"
    }
}

fun transactionDraftLocationVisibility(
    expanded: Boolean,
    draft: AiTransactionDraftUiModel?,
    showLocation: Boolean,
): TransactionDraftLocationVisibility {
    val hasTextLocation = draft?.hasLocation == true
    val hasMapLocation = draft?.location?.hasValidCoordinates() == true
    return TransactionDraftLocationVisibility(
        showCollapsedLine = showLocation && !expanded && hasTextLocation,
        showExpandedSection = showLocation && expanded && hasTextLocation,
        showMapPreview = showLocation && expanded && hasMapLocation,
    )
}

enum class AiChatMessageUiRole {
    User,
    Assistant,
}

enum class AiDraftStatusUiModel {
    Pending,
    Confirmed,
    Rejected,
    Expired,
    Failed,
    Unknown,
}

enum class AiChatMessageUiType {
    Text,
    Clarification,
    UserImage,
    Progress,
    TransactionDraft,
    TransactionDraftLocation,
    ReportSummary,
    BillScan,
    BillScanDraft,
    BudgetDraft,
    Loading,
    Error,
}

enum class UploadStatusUiModel {
    LocalOnly,
    Uploading,
    Uploaded,
    Failed,
}

enum class AiChatProgressStepUiModel {
    UploadingImage,
    ReadingReceipt,
    ExtractingItems,
    BuildingDraft,
    Done,
}

data class AiRetryActionUiModel(
    val type: AiRetryActionTypeUiModel,
    val uriString: String? = null,
    val uploadId: String? = null,
)

enum class AiRetryActionTypeUiModel {
    UploadBillImage,
    ScanUploadedBill,
}
