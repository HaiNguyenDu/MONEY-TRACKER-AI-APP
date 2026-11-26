package com.example.moneytrackerai.feature.transaction.presentation.add

import android.net.Uri
import com.example.moneytrackerai.feature.transaction.domain.model.TransactionType
import com.example.moneytrackerai.feature.transaction.presentation.add.component.TransactionItemFormResult
import com.example.moneytrackerai.shared.component.datetime.DateTimePickerResult
import com.example.moneytrackerai.shared.component.location.TransactionLocationUiModel

sealed interface AddTransactionUiEvent {
    data object OnBackClick : AddTransactionUiEvent
    data class OnTypeSelected(val type: TransactionType) : AddTransactionUiEvent
    data class OnAmountChanged(val amount: String) : AddTransactionUiEvent
    data object OnCurrencyClick : AddTransactionUiEvent
    data class OnCurrencyChanged(val currencyCode: String) : AddTransactionUiEvent
    data class OnTitleChanged(val title: String) : AddTransactionUiEvent
    data class OnDescriptionChanged(val description: String) : AddTransactionUiEvent
    data object OnWalletClick : AddTransactionUiEvent
    data class OnWalletSelected(val wallet: TransactionWalletOptionUiModel) : AddTransactionUiEvent
    data object OnDismissWalletPicker : AddTransactionUiEvent
    data object OnCategoryClick : AddTransactionUiEvent
    data object OnRetryCategoriesClick : AddTransactionUiEvent
    data class OnCategorySelected(val category: TransactionCategoryOptionUiModel) : AddTransactionUiEvent
    data object OnDismissCategoryPicker : AddTransactionUiEvent
    data object OnDateTimeClick : AddTransactionUiEvent
    data class OnDateTimeSelected(val result: DateTimePickerResult) : AddTransactionUiEvent
    data object OnDismissDateTimePicker : AddTransactionUiEvent
    data class OnNoteChanged(val note: String) : AddTransactionUiEvent
    data object OnConfirmAiSuggestion : AddTransactionUiEvent
    data object OnAddItemClick : AddTransactionUiEvent
    data class OnEditItemClick(val itemId: String) : AddTransactionUiEvent
    data class OnDeleteItemClick(val itemId: String) : AddTransactionUiEvent
    data class OnItemFormSaved(val result: TransactionItemFormResult) : AddTransactionUiEvent
    data object OnDismissItemEditor : AddTransactionUiEvent
    data object OnAddAttachmentClick : AddTransactionUiEvent
    data object OnRetakePhotoClick : AddTransactionUiEvent
    data object OnUploadNewAttachmentClick : AddTransactionUiEvent
    data class OnImageSelected(val uri: Uri) : AddTransactionUiEvent
    data class OnRemoveImageClick(val url: String) : AddTransactionUiEvent
    data object OnLocationClick : AddTransactionUiEvent
    data class OnLocationSelected(val location: TransactionLocationUiModel) : AddTransactionUiEvent
    data object OnLocationCleared : AddTransactionUiEvent
    data object OnDismissLocationPicker : AddTransactionUiEvent
    data class OnExcludeFromReportChanged(val excluded: Boolean) : AddTransactionUiEvent
    data object OnCancelClick : AddTransactionUiEvent
    data object OnSaveClick : AddTransactionUiEvent
    data object OnRetryClick : AddTransactionUiEvent
    data object OnDismissDiscardDialog : AddTransactionUiEvent
    data object OnConfirmDiscard : AddTransactionUiEvent
    data object OnDismissError : AddTransactionUiEvent
}
