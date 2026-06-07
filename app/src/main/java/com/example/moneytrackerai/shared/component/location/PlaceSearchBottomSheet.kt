package com.example.moneytrackerai.shared.component.location

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.common.notification.AppNotificationType
import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.core.designsystem.MoneyTrackerTypography
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtShapes
import com.example.moneytrackerai.core.designsystem.MtSpacing
import com.example.moneytrackerai.core.designsystem.component.MtGhostButton
import com.example.moneytrackerai.core.designsystem.component.MtOutlinedButton
import com.example.moneytrackerai.core.designsystem.component.MtPrimaryButton
import com.example.moneytrackerai.feature.location.domain.model.PlaceSuggestion
import com.example.moneytrackerai.feature.location.domain.model.TransactionLocation
import com.example.moneytrackerai.feature.location.domain.model.TransactionLocationSource
import com.example.moneytrackerai.feature.location.domain.usecase.GetPlaceDetailUseCase
import com.example.moneytrackerai.feature.location.domain.usecase.SearchPlaceSuggestionsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaceSearchBottomSheet(
    visible: Boolean,
    currentLocation: TransactionLocationUiModel?,
    onDismiss: () -> Unit,
    onLocationSelected: (TransactionLocationUiModel) -> Unit,
    onLocationCleared: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PlaceSearchViewModel = hiltViewModel(),
) {
    if (!visible) return

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    LaunchedEffect(visible, currentLocation) {
        viewModel.setCurrentLocation(currentLocation)
    }

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                PlaceSearchEffect.Dismiss -> onDismiss()
                PlaceSearchEffect.LocationCleared -> onLocationCleared()
                is PlaceSearchEffect.LocationSelected -> onLocationSelected(effect.location)
                is PlaceSearchEffect.ShowSnackbar -> Unit
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = { viewModel.onEvent(PlaceSearchEvent.Dismiss) },
        modifier = modifier.testTag(PlaceSearchTestTags.BottomSheet),
        sheetState = sheetState,
        containerColor = PlaceSheetColor,
        contentColor = MtColors.TextPrimary,
        dragHandle = { PlaceSheetHandle() },
        shape = androidx.compose.foundation.shape.RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    ) {
        PlaceSearchContent(
            uiState = uiState,
            onEvent = viewModel::onEvent,
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.88f)
                .imePadding()
                .navigationBarsPadding(),
        )
    }
}

@HiltViewModel
class PlaceSearchViewModel @Inject constructor(
    private val searchSuggestions: SearchPlaceSuggestionsUseCase,
    private val getPlaceDetail: GetPlaceDetailUseCase,
) : ViewModel() {
    private val _uiState = MutableStateFlow(PlaceSearchUiState())
    val uiState = _uiState.asStateFlow()

    private val _effect = Channel<PlaceSearchEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    private var searchJob: Job? = null
    private var lastSearchQuery: String = ""

    fun setCurrentLocation(location: TransactionLocationUiModel?) {
        _uiState.update { state ->
            state.copy(
                currentLocation = location,
                selectedLocation = state.selectedLocation ?: location,
            )
        }
    }

    fun onEvent(event: PlaceSearchEvent) {
        when (event) {
            is PlaceSearchEvent.QueryChanged -> updateQuery(event.query)
            is PlaceSearchEvent.HintClicked -> updateQuery(event.value)
            is PlaceSearchEvent.SuggestionClicked -> resolveSuggestion(event.suggestion)
            PlaceSearchEvent.ClearQuery -> {
                searchJob?.cancel()
                _uiState.update {
                    it.copy(
                        query = "",
                        selectedSuggestion = null,
                        selectedLocation = it.currentLocation,
                        suggestions = emptyList(),
                        isSearching = false,
                        errorMessageRes = null,
                        detailErrorMessageRes = null,
                        noResults = false,
                    )
                }
            }
            PlaceSearchEvent.ClearSelectedLocation -> {
                _uiState.update { it.copy(selectedSuggestion = null, selectedLocation = null, detailErrorMessageRes = null) }
            }
            PlaceSearchEvent.Retry -> search(query = _uiState.value.query, immediate = true)
            PlaceSearchEvent.UseSelectedLocation -> {
                val selected = _uiState.value.selectedLocation ?: return
                sendEffect(PlaceSearchEffect.LocationSelected(selected))
                sendEffect(PlaceSearchEffect.Dismiss)
            }
            PlaceSearchEvent.RemoveCurrentLocation -> {
                _uiState.update {
                    it.copy(currentLocation = null, selectedSuggestion = null, selectedLocation = null)
                }
                sendEffect(PlaceSearchEffect.LocationCleared)
                sendEffect(PlaceSearchEffect.Dismiss)
            }
            PlaceSearchEvent.Dismiss -> sendEffect(PlaceSearchEffect.Dismiss)
        }
    }

    private fun updateQuery(query: String) {
        _uiState.update {
            it.copy(
                query = query,
                selectedSuggestion = null,
                selectedLocation = if (query == it.query) it.selectedLocation else it.currentLocation,
                errorMessageRes = null,
                detailErrorMessageRes = null,
                noResults = false,
            )
        }
        search(query = query, immediate = false)
    }

    private fun search(query: String, immediate: Boolean) {
        searchJob?.cancel()
        val cleaned = query.trim()
        if (cleaned.length < MinSearchLength) {
            _uiState.update {
                it.copy(
                    suggestions = emptyList(),
                    isSearching = false,
                    errorMessageRes = null,
                    noResults = false,
                )
            }
            return
        }
        searchJob = viewModelScope.launch {
            if (!immediate) delay(SearchDebounceMs)
            lastSearchQuery = cleaned
            _uiState.update { it.copy(isSearching = true, errorMessageRes = null, noResults = false) }
            when (val result = searchSuggestions(cleaned, limit = SearchLimit)) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(
                            suggestions = result.data.map { suggestion -> suggestion.toUiModel() },
                            isSearching = false,
                            noResults = result.data.isEmpty(),
                            errorMessageRes = null,
                        )
                    }
                }
                is AppResult.Error -> {
                    val messageRes = when (result.error) {
                        is com.example.moneytrackerai.core.common.result.AppError.Validation ->
                            R.string.place_search_validation_message
                        else -> R.string.place_search_error_title
                    }
                    _uiState.update {
                        it.copy(
                            isSearching = false,
                            suggestions = emptyList(),
                            noResults = false,
                            errorMessageRes = messageRes,
                        )
                    }
                }
            }
        }
    }

    private fun resolveSuggestion(suggestion: PlaceSuggestionUiModel) {
        if (_uiState.value.isResolvingDetail) return
        _uiState.update {
            it.copy(
                selectedSuggestion = suggestion,
                isResolvingDetail = true,
                errorMessageRes = null,
                detailErrorMessageRes = null,
            )
        }
        viewModelScope.launch {
            when (val result = getPlaceDetail(suggestion.placeId)) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(
                            selectedLocation = result.data.toUiModel(fallbackSuggestion = suggestion),
                            isResolvingDetail = false,
                            errorMessageRes = null,
                        )
                    }
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isResolvingDetail = false,
                            detailErrorMessageRes = if (
                                result.error is com.example.moneytrackerai.core.common.result.AppError.NotFound
                            ) {
                                R.string.place_search_detail_not_found
                            } else {
                                R.string.place_search_detail_error
                            },
                        )
                    }
                }
            }
        }
    }

    private fun sendEffect(effect: PlaceSearchEffect) {
        viewModelScope.launch { _effect.send(effect) }
    }
}

@Composable
private fun PlaceSearchContent(
    uiState: PlaceSearchUiState,
    onEvent: (PlaceSearchEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .background(PlaceSheetBrush)
            .padding(horizontal = 20.dp)
            .padding(bottom = 12.dp),
    ) {
        PlaceHeader(onDismiss = { onEvent(PlaceSearchEvent.Dismiss) })
        Spacer(modifier = Modifier.height(14.dp))
        AnimatedVisibility(
            visible = uiState.currentLocation != null,
            enter = fadeIn(tween(180)) + expandVertically(tween(220)),
            exit = fadeOut(tween(140)) + shrinkVertically(tween(180)),
        ) {
            CurrentLocationCard(
                location = uiState.currentLocation ?: return@AnimatedVisibility,
                onChangeClick = { onEvent(PlaceSearchEvent.ClearQuery) },
                onRemoveClick = { onEvent(PlaceSearchEvent.RemoveCurrentLocation) },
            )
        }
        if (uiState.currentLocation != null) Spacer(modifier = Modifier.height(12.dp))
        PlaceSearchInput(
            query = uiState.query,
            onQueryChange = { onEvent(PlaceSearchEvent.QueryChanged(it)) },
            onClear = { onEvent(PlaceSearchEvent.ClearQuery) },
        )
        Spacer(modifier = Modifier.height(12.dp))
        HintChips(onHintClick = { onEvent(PlaceSearchEvent.HintClicked(it)) })
        Spacer(modifier = Modifier.height(16.dp))

        AnimatedContent(
            targetState = uiState.contentState,
            transitionSpec = {
                (fadeIn(tween(180)) + expandVertically(tween(220))).togetherWith(
                    fadeOut(tween(140)) + shrinkVertically(tween(180)),
                ).using(SizeTransform(clip = false))
            },
            label = "PlaceSearchState",
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .animateContentSize(),
        ) { contentState ->
            when (contentState) {
                PlaceSearchContentState.Empty -> PlaceEmptyState()
                PlaceSearchContentState.Loading -> PlaceLoadingState()
                PlaceSearchContentState.Results -> PlaceResultsState(uiState = uiState, onEvent = onEvent)
                PlaceSearchContentState.Selected -> PlaceResultsState(uiState = uiState, onEvent = onEvent)
                PlaceSearchContentState.NoResults -> PlaceNoResultsState(onClearClick = { onEvent(PlaceSearchEvent.ClearQuery) })
                PlaceSearchContentState.Error -> PlaceErrorState(onRetryClick = { onEvent(PlaceSearchEvent.Retry) })
            }
        }

        PlaceFooter(uiState = uiState, onEvent = onEvent)
    }
}

@Composable
private fun PlaceSheetHandle() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(PlaceSheetColor)
            .padding(top = 8.dp, bottom = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(width = 34.dp, height = 4.dp)
                .clip(MtShapes.pill)
                .background(MtColors.TextMuted.copy(alpha = 0.42f)),
        )
    }
}

@Composable
private fun PlaceHeader(onDismiss: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        SoftIcon(Icons.Rounded.LocationOn, tint = MtColors.Primary)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(id = R.string.place_search_title),
                color = MtColors.TextPrimary,
                style = MoneyTrackerTypography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            )
            Text(
                text = stringResource(id = R.string.place_search_subtitle),
                color = MtColors.TextSecondary,
                style = MoneyTrackerTypography.smallCaption,
            )
        }
        Surface(
            onClick = onDismiss,
            shape = CircleShape,
            color = MtColors.Muted.copy(alpha = 0.5f),
            modifier = Modifier.size(34.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = null,
                    tint = MtColors.TextSecondary,
                    modifier = Modifier.size(17.dp),
                )
            }
        }
    }
}

@Composable
private fun PlaceSearchInput(
    query: String,
    onQueryChange: (String) -> Unit,
    onClear: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val borderColor by animateColorAsState(
        targetValue = if (focused) MtColors.Primary else MtColors.Stroke.copy(alpha = 0.42f),
        animationSpec = tween(180),
        label = "PlaceSearchInputBorder",
    )
    BasicTextField(
        value = query,
        onValueChange = onQueryChange,
        singleLine = true,
        textStyle = MoneyTrackerTypography.bodySmall.copy(color = MtColors.TextPrimary),
        cursorBrush = SolidColor(MtColors.Primary),
        interactionSource = interactionSource,
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .testTag(PlaceSearchTestTags.Input)
            .clip(MtShapes.large)
            .background(MtColors.SurfaceCardAlt.copy(alpha = 0.9f))
            .border(1.dp, borderColor, MtShapes.large),
        decorationBox = { innerTextField ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = if (focused) MtColors.Primary else MtColors.TextSecondary,
                    modifier = Modifier.size(18.dp),
                )
                Box(modifier = Modifier.weight(1f)) {
                    if (query.isBlank()) {
                        Text(
                            text = stringResource(id = R.string.place_search_placeholder),
                            color = MtColors.TextMuted,
                            style = MoneyTrackerTypography.caption,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    innerTextField()
                }
                AnimatedVisibility(visible = query.isNotBlank()) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = null,
                        tint = MtColors.TextMuted,
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onClear)
                            .testTag(PlaceSearchTestTags.ClearButton)
                            .padding(3.dp),
                    )
                }
            }
        },
    )
}

@Composable
private fun HintChips(onHintClick: (String) -> Unit) {
    val hints = listOf("WinMart", "Highlands Coffee", "Lotte Mart", "Đà Nẵng")
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        hints.forEach { hint ->
            Surface(
                onClick = { onHintClick(hint) },
                shape = MtShapes.pill,
                color = MtColors.Muted.copy(alpha = 0.42f),
                border = BorderStroke(1.dp, MtColors.Stroke.copy(alpha = 0.32f)),
                modifier = Modifier.testTag(PlaceSearchTestTags.HintChip),
            ) {
                Text(
                    text = hint,
                    color = MtColors.TextSecondary,
                    style = MoneyTrackerTypography.smallCaption.copy(fontWeight = FontWeight.Medium),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun PlaceEmptyState() {
    CenterState(
        testTag = PlaceSearchTestTags.EmptyState,
        icon = Icons.Rounded.Place,
        iconTint = MtColors.Primary,
        title = stringResource(id = R.string.place_search_empty_title),
        description = stringResource(id = R.string.place_search_empty_description),
    )
}

@Composable
private fun PlaceNoResultsState(onClearClick: () -> Unit) {
    CenterState(
        testTag = PlaceSearchTestTags.NoResultsState,
        icon = Icons.Rounded.Search,
        iconTint = MtColors.TextMuted,
        title = stringResource(id = R.string.place_search_no_results_title),
        description = stringResource(id = R.string.place_search_no_results_description),
        action = {
            MtOutlinedButton(
                text = stringResource(id = R.string.place_search_clear_search),
                onClick = onClearClick,
                modifier = Modifier.heightIn(min = 44.dp),
            )
        },
    )
}

@Composable
private fun PlaceErrorState(onRetryClick: () -> Unit) {
    CenterState(
        testTag = PlaceSearchTestTags.ErrorState,
        icon = Icons.Rounded.Refresh,
        iconTint = MtColors.SecondaryAccent,
        title = stringResource(id = R.string.place_search_error_title),
        description = stringResource(id = R.string.place_search_error_description),
        action = {
            MtOutlinedButton(
                text = stringResource(id = R.string.common_retry),
                onClick = onRetryClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 46.dp),
            )
        },
    )
}

@Composable
private fun CenterState(
    testTag: String,
    icon: ImageVector,
    iconTint: Color,
    title: String,
    description: String,
    action: (@Composable () -> Unit)? = null,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
            .padding(top = 30.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        SoftIcon(icon = icon, tint = iconTint, size = 56.dp, iconSize = 23.dp)
        Text(
            text = title,
            color = MtColors.TextPrimary,
            style = MoneyTrackerTypography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
        )
        Text(
            text = description,
            color = MtColors.TextSecondary,
            style = MoneyTrackerTypography.caption,
            modifier = Modifier.padding(horizontal = 28.dp),
        )
        action?.let {
            Spacer(modifier = Modifier.height(6.dp))
            it()
        }
    }
}

@Composable
private fun PlaceLoadingState() {
    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(PlaceSearchTestTags.Loading),
        contentPadding = PaddingValues(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Text(
                text = stringResource(id = R.string.place_search_loading),
                color = MtColors.TextMuted,
                style = MoneyTrackerTypography.smallCaption.copy(fontWeight = FontWeight.SemiBold),
            )
        }
        items(5) {
            PlaceSkeletonRow()
        }
    }
}

@Composable
private fun PlaceResultsState(
    uiState: PlaceSearchUiState,
    onEvent: (PlaceSearchEvent) -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(PlaceSearchTestTags.ResultList),
        contentPadding = PaddingValues(bottom = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Text(
                text = pluralStringResource(
                    id = R.plurals.place_search_results_count,
                    count = uiState.suggestions.size,
                    uiState.suggestions.size,
                ),
                color = MtColors.TextMuted,
                style = MoneyTrackerTypography.smallCaption.copy(fontWeight = FontWeight.SemiBold),
            )
        }
        uiState.detailErrorMessageRes?.let { messageRes ->
            item {
                InlinePlaceError(message = stringResource(id = messageRes))
            }
        }
        items(uiState.suggestions, key = { it.placeId }) { suggestion ->
            PlaceResultRow(
                suggestion = suggestion,
                selected = uiState.selectedSuggestion?.placeId == suggestion.placeId,
                resolving = uiState.isResolvingDetail && uiState.selectedSuggestion?.placeId == suggestion.placeId,
                onClick = { onEvent(PlaceSearchEvent.SuggestionClicked(suggestion)) },
            )
        }
        item {
            AnimatedVisibility(
                visible = uiState.selectedLocation != null,
                enter = fadeIn(tween(180)) + expandVertically(tween(220)),
                exit = fadeOut(tween(140)) + shrinkVertically(tween(180)),
            ) {
                SelectedLocationCard(
                    location = uiState.selectedLocation ?: return@AnimatedVisibility,
                    onClearClick = { onEvent(PlaceSearchEvent.ClearSelectedLocation) },
                )
            }
        }
    }
}

@Composable
private fun InlinePlaceError(message: String) {
    Surface(
        shape = MtShapes.large,
        color = MtColors.Danger.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, MtColors.Danger.copy(alpha = 0.24f)),
    ) {
        Text(
            text = message,
            color = MtColors.TextPrimary,
            style = MoneyTrackerTypography.smallCaption,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
        )
    }
}

@Composable
private fun PlaceResultRow(
    suggestion: PlaceSuggestionUiModel,
    selected: Boolean,
    resolving: Boolean,
    onClick: () -> Unit,
) {
    val background by animateColorAsState(
        targetValue = if (selected) MtColors.Primary.copy(alpha = 0.18f) else MtColors.SurfaceCard.copy(alpha = 0.48f),
        animationSpec = tween(180),
        label = "PlaceResultBackground",
    )
    val border by animateColorAsState(
        targetValue = if (selected) MtColors.Primary.copy(alpha = 0.78f) else MtColors.Stroke.copy(alpha = 0.2f),
        animationSpec = tween(180),
        label = "PlaceResultBorder",
    )
    Surface(
        onClick = onClick,
        shape = MtShapes.large,
        color = background,
        border = BorderStroke(1.dp, border),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 70.dp)
            .testTag(PlaceSearchTestTags.ResultItem),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SoftIcon(
                icon = Icons.Rounded.Apartment,
                tint = if (selected) MtColors.Primary else MtColors.TextMuted,
                size = 38.dp,
                iconSize = 17.dp,
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = suggestion.name.ifBlank { suggestion.description },
                    color = MtColors.TextPrimary,
                    style = MoneyTrackerTypography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = suggestion.address,
                    color = MtColors.TextSecondary,
                    style = MoneyTrackerTypography.smallCaption,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            when {
                resolving -> CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    color = MtColors.Primary,
                    strokeWidth = 2.dp,
                )
                selected -> Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = MtColors.Primary,
                    modifier = Modifier.size(20.dp),
                )
                else -> Icon(
                    imageVector = Icons.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MtColors.TextMuted,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
private fun CurrentLocationCard(
    location: TransactionLocationUiModel,
    onChangeClick: () -> Unit,
    onRemoveClick: () -> Unit,
) {
    LocationPreviewCard(
        label = stringResource(id = R.string.place_search_current_location),
        location = location,
        icon = Icons.Rounded.MyLocation,
        actionText = stringResource(id = R.string.place_search_change),
        onActionClick = onChangeClick,
        footerActionText = stringResource(id = R.string.place_search_clear_location),
        onFooterActionClick = onRemoveClick,
    )
}

@Composable
private fun SelectedLocationCard(
    location: TransactionLocationUiModel,
    onClearClick: () -> Unit,
) {
    LocationPreviewCard(
        label = stringResource(id = R.string.place_search_selected),
        location = location,
        icon = Icons.Rounded.CheckCircle,
        actionText = stringResource(id = R.string.place_search_clear),
        onActionClick = onClearClick,
        modifier = Modifier.testTag(PlaceSearchTestTags.SelectedCard),
    )
}

@Composable
private fun LocationPreviewCard(
    label: String,
    location: TransactionLocationUiModel,
    icon: ImageVector,
    actionText: String,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier,
    footerActionText: String? = null,
    onFooterActionClick: (() -> Unit)? = null,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MtShapes.large,
        color = MtColors.Primary.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, MtColors.Primary.copy(alpha = 0.32f)),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                SoftIcon(icon = icon, tint = MtColors.Primary, size = 36.dp, iconSize = 17.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = label,
                        color = MtColors.TextMuted,
                        style = MoneyTrackerTypography.smallCaption.copy(fontWeight = FontWeight.Bold),
                    )
                    Text(
                        text = location.name,
                        color = MtColors.TextPrimary,
                        style = MoneyTrackerTypography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = location.address,
                        color = MtColors.TextSecondary,
                        style = MoneyTrackerTypography.smallCaption,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    text = actionText,
                    color = MtColors.SecondaryAccent,
                    style = MoneyTrackerTypography.smallCaption.copy(fontWeight = FontWeight.SemiBold),
                    modifier = Modifier
                        .clip(MtShapes.pill)
                        .clickable(onClick = onActionClick)
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                )
            }
            footerActionText?.let { text ->
                Text(
                    text = text,
                    color = MtColors.Danger.copy(alpha = 0.82f),
                    style = MoneyTrackerTypography.smallCaption.copy(fontWeight = FontWeight.Medium),
                    modifier = Modifier
                        .clip(MtShapes.pill)
                        .clickable(enabled = onFooterActionClick != null) { onFooterActionClick?.invoke() }
                        .padding(vertical = 4.dp),
                )
            }
        }
    }
}

@Composable
private fun PlaceFooter(
    uiState: PlaceSearchUiState,
    onEvent: (PlaceSearchEvent) -> Unit,
) {
    val enabled = uiState.selectedLocation?.hasValidCoordinates() == true
    val alpha by animateFloatAsState(
        targetValue = if (enabled) 1f else 0.52f,
        animationSpec = tween(180),
        label = "PlaceUseButtonAlpha",
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        MtPrimaryButton(
            text = stringResource(
                id = if (enabled) R.string.place_search_use_location else R.string.place_search_choose_location,
            ),
            onClick = { onEvent(PlaceSearchEvent.UseSelectedLocation) },
            enabled = enabled,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .alpha(alpha)
                .testTag(PlaceSearchTestTags.UseLocationButton),
        )
        AnimatedVisibility(visible = uiState.selectedLocation != null || uiState.currentLocation != null) {
            MtGhostButton(
                text = stringResource(id = R.string.place_search_clear_location),
                onClick = { onEvent(PlaceSearchEvent.RemoveCurrentLocation) },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 42.dp)
                    .testTag(PlaceSearchTestTags.ClearLocationButton),
            )
        }
    }
}

@Composable
private fun PlaceSkeletonRow() {
    val transition = rememberInfiniteTransition(label = "PlaceSkeleton")
    val alpha by transition.animateFloat(
        initialValue = 0.28f,
        targetValue = 0.68f,
        animationSpec = infiniteRepeatable(animation = tween(950), repeatMode = RepeatMode.Reverse),
        label = "PlaceSkeletonAlpha",
    )
    Surface(
        shape = MtShapes.large,
        color = MtColors.SurfaceCard.copy(alpha = 0.42f),
        border = BorderStroke(1.dp, MtColors.Stroke.copy(alpha = 0.12f)),
        modifier = Modifier
            .fillMaxWidth()
            .height(70.dp),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(MtShapes.large)
                    .background(MtColors.Muted.copy(alpha = alpha)),
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.65f)
                        .height(10.dp)
                        .clip(MtShapes.pill)
                        .background(MtColors.Muted.copy(alpha = alpha)),
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.86f)
                        .height(8.dp)
                        .clip(MtShapes.pill)
                        .background(MtColors.Muted.copy(alpha = alpha * 0.82f)),
                )
            }
        }
    }
}

@Composable
private fun SoftIcon(
    icon: ImageVector,
    tint: Color,
    size: androidx.compose.ui.unit.Dp = 38.dp,
    iconSize: androidx.compose.ui.unit.Dp = 18.dp,
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(tint.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(iconSize),
        )
    }
}

data class PlaceSearchUiState(
    val query: String = "",
    val currentLocation: TransactionLocationUiModel? = null,
    val selectedSuggestion: PlaceSuggestionUiModel? = null,
    val selectedLocation: TransactionLocationUiModel? = null,
    val suggestions: List<PlaceSuggestionUiModel> = emptyList(),
    val isSearching: Boolean = false,
    val isResolvingDetail: Boolean = false,
    @StringRes val errorMessageRes: Int? = null,
    @StringRes val detailErrorMessageRes: Int? = null,
    val noResults: Boolean = false,
) {
    val contentState: PlaceSearchContentState
        get() = when {
            query.trim().length < MinSearchLength -> PlaceSearchContentState.Empty
            isSearching -> PlaceSearchContentState.Loading
            errorMessageRes != null -> PlaceSearchContentState.Error
            noResults -> PlaceSearchContentState.NoResults
            selectedLocation != null && suggestions.isNotEmpty() -> PlaceSearchContentState.Selected
            suggestions.isNotEmpty() -> PlaceSearchContentState.Results
            else -> PlaceSearchContentState.Empty
        }
}

data class PlaceSuggestionUiModel(
    val placeId: String,
    val name: String,
    val address: String,
    val description: String,
    val provider: String,
)

sealed interface PlaceSearchEvent {
    data class QueryChanged(val query: String) : PlaceSearchEvent
    data class HintClicked(val value: String) : PlaceSearchEvent
    data class SuggestionClicked(val suggestion: PlaceSuggestionUiModel) : PlaceSearchEvent
    data object ClearQuery : PlaceSearchEvent
    data object ClearSelectedLocation : PlaceSearchEvent
    data object Retry : PlaceSearchEvent
    data object UseSelectedLocation : PlaceSearchEvent
    data object RemoveCurrentLocation : PlaceSearchEvent
    data object Dismiss : PlaceSearchEvent
}

sealed interface PlaceSearchEffect {
    data class LocationSelected(val location: TransactionLocationUiModel) : PlaceSearchEffect
    data object LocationCleared : PlaceSearchEffect
    data object Dismiss : PlaceSearchEffect
    data class ShowSnackbar(val message: String) : PlaceSearchEffect
}

enum class PlaceSearchContentState {
    Empty,
    Loading,
    Results,
    Selected,
    NoResults,
    Error,
}

object PlaceSearchTestTags {
    const val BottomSheet = "PlaceSearchBottomSheet"
    const val Input = "PlaceSearchInput"
    const val ClearButton = "PlaceSearchClearButton"
    const val HintChip = "PlaceSearchHintChip"
    const val Loading = "PlaceSearchLoading"
    const val EmptyState = "PlaceSearchEmptyState"
    const val ResultList = "PlaceSearchResultList"
    const val ResultItem = "PlaceSearchResultItem"
    const val SelectedCard = "PlaceSearchSelectedCard"
    const val UseLocationButton = "PlaceSearchUseLocationButton"
    const val ClearLocationButton = "PlaceSearchClearLocationButton"
    const val ErrorState = "PlaceSearchErrorState"
    const val NoResultsState = "PlaceSearchNoResultsState"
}

private fun PlaceSuggestion.toUiModel(): PlaceSuggestionUiModel {
    return PlaceSuggestionUiModel(
        placeId = placeId,
        name = name.orEmpty(),
        address = address,
        description = description,
        provider = provider,
    )
}

private fun TransactionLocation.toUiModel(
    fallbackSuggestion: PlaceSuggestionUiModel,
): TransactionLocationUiModel {
    return TransactionLocationUiModel(
        id = null,
        placeId = null,
        name = placeName?.takeIf { it.isNotBlank() }
            ?: fallbackSuggestion.name.takeIf { it.isNotBlank() }
            ?: fallbackSuggestion.description,
        address = address?.takeIf { it.isNotBlank() } ?: fallbackSuggestion.address,
        latitude = latitude,
        longitude = longitude,
        externalPlaceId = externalPlaceId ?: fallbackSuggestion.placeId,
        provider = provider ?: fallbackSuggestion.provider,
        source = source.toUiModel(),
    )
}

private fun TransactionLocationSource.toUiModel(): TransactionLocationSourceUi {
    return when (this) {
        TransactionLocationSource.MANUAL_SEARCH -> TransactionLocationSourceUi.MANUAL_SEARCH
        TransactionLocationSource.AI_TEXT_EXTRACTED -> TransactionLocationSourceUi.AI_TEXT_EXTRACTED
        TransactionLocationSource.BILL_EXTRACTED -> TransactionLocationSourceUi.BILL_EXTRACTED
        TransactionLocationSource.CURRENT_LOCATION -> TransactionLocationSourceUi.CURRENT_LOCATION
        TransactionLocationSource.MANUAL_PICK -> TransactionLocationSourceUi.MANUAL_PICK
        TransactionLocationSource.MERCHANT_INFERRED -> TransactionLocationSourceUi.MERCHANT_INFERRED
        TransactionLocationSource.UNKNOWN -> TransactionLocationSourceUi.UNKNOWN
    }
}

private const val MinSearchLength = 2
private const val SearchLimit = 8
private const val SearchDebounceMs = 350L

private val PlaceSheetColor = Color(0xFF171843)
private val PlaceSheetBrush = Brush.verticalGradient(
    colors = listOf(
        Color(0xFF171843),
        MtColors.Background,
    ),
)
