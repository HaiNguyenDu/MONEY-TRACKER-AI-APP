package com.example.moneytrackerai.shared.component.datetime

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.designsystem.MoneyTrackerTypography
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtShapes
import com.example.moneytrackerai.core.designsystem.MtSpacing
import com.example.moneytrackerai.shared.component.timeperiod.TimePeriodDate
import java.text.DateFormatSymbols
import java.util.Calendar
import java.util.Locale

data class DateTimePickerResult(
    val date: TimePeriodDate,
    val hour: Int,
    val minute: Int,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateTimePickerBottomSheet(
    visible: Boolean,
    initialSelection: DateTimePickerResult,
    onDismissRequest: () -> Unit,
    onApply: (DateTimePickerResult) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (!visible) return

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var pickerState by remember(initialSelection) {
        mutableStateOf(DateTimePickerState.from(initialSelection))
    }
    val locale = LocalConfiguration.current.locales[0] ?: LocalLocale.current.platformLocale

    LaunchedEffect(visible, initialSelection) {
        if (visible) pickerState = DateTimePickerState.from(initialSelection)
    }

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        sheetState = sheetState,
        dragHandle = null,
        shape = MtShapes.xLarge,
        containerColor = Color.Transparent,
        scrimColor = MtColors.Background.copy(alpha = 0.68f),
    ) {
        DateTimePickerContent(
            state = pickerState,
            locale = locale,
            onStateChange = { pickerState = it },
            onDismissRequest = onDismissRequest,
            onApply = {
                onApply(
                    DateTimePickerResult(
                        date = pickerState.selectedDate,
                        hour = pickerState.hour,
                        minute = pickerState.minute,
                    )
                )
            },
        )
    }
}

@Composable
private fun DateTimePickerContent(
    state: DateTimePickerState,
    locale: Locale,
    onStateChange: (DateTimePickerState) -> Unit,
    onDismissRequest: () -> Unit,
    onApply: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.86f),
        shape = MtShapes.xLarge,
        color = MtColors.SurfaceCard,
        border = BorderStroke(1.dp, MtColors.Stroke.copy(alpha = 0.46f)),
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MtColors.SurfaceCard.copy(alpha = 0.98f),
                            MtColors.SurfaceCardAlt.copy(alpha = 0.98f),
                            MtColors.Background.copy(alpha = 0.98f),
                        )
                    )
                )
                .navigationBarsPadding()
                .padding(
                    start = MtSpacing.xl,
                    top = MtSpacing.md,
                    end = MtSpacing.xl,
                    bottom = MtSpacing.lg,
                ),
            verticalArrangement = Arrangement.spacedBy(MtSpacing.md),
        ) {
            DateTimeHeader(onDismissRequest = onDismissRequest)
            SelectedDateTimePreview(state = state, locale = locale)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(MtSpacing.md),
            ) {
                CalendarCard(
                    state = state,
                    locale = locale,
                    onStateChange = onStateChange,
                )
                TimeCard(
                    hour = state.hour,
                    minute = state.minute,
                    onTimeChange = { hour, minute ->
                        onStateChange(state.copy(hour = hour, minute = minute))
                    },
                )
            }
            DateTimeFooter(
                onCancelClick = onDismissRequest,
                onApplyClick = onApply,
            )
        }
    }
}

@Composable
private fun DateTimeHeader(
    onDismissRequest: () -> Unit,
) {
    val closeContentDescription = stringResource(R.string.date_time_picker_cd_close)
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MtSpacing.md),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.date_time_picker_title),
                style = MoneyTrackerTypography.heading2.copy(fontWeight = FontWeight.SemiBold),
                color = MtColors.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(R.string.date_time_picker_subtitle),
                style = MoneyTrackerTypography.caption,
                color = MtColors.TextSecondary.copy(alpha = 0.78f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Surface(
            onClick = onDismissRequest,
            modifier = Modifier
                .size(42.dp)
                .semantics { contentDescription = closeContentDescription },
            shape = MtShapes.pill,
            color = MtColors.Muted.copy(alpha = 0.72f),
            contentColor = MtColors.TextSecondary,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
private fun SelectedDateTimePreview(
    state: DateTimePickerState,
    locale: Locale,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MtShapes.large,
        color = MtColors.Primary.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, MtColors.Primary.copy(alpha = 0.28f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = MtSpacing.md, vertical = MtSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm),
        ) {
            Surface(
                shape = MtShapes.pill,
                color = MtColors.Primary,
                contentColor = MtColors.TextPrimary,
                modifier = Modifier.size(32.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = formatDate(state.selectedDate, locale),
                    style = MoneyTrackerTypography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MtColors.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = formatTime(state.hour, state.minute),
                    style = MoneyTrackerTypography.caption,
                    color = MtColors.TextSecondary,
                )
            }
        }
    }
}

@Composable
private fun CalendarCard(
    state: DateTimePickerState,
    locale: Locale,
    onStateChange: (DateTimePickerState) -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MtShapes.card,
        color = MtColors.SurfaceCardAlt.copy(alpha = 0.78f),
        border = BorderStroke(1.dp, MtColors.Stroke.copy(alpha = 0.42f)),
    ) {
        Column(
            modifier = Modifier.padding(MtSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(MtSpacing.sm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                MonthNavButton(
                    contentDescription = stringResource(R.string.date_time_picker_cd_previous_month),
                    onClick = {
                        val previous = TimePeriodDate(state.visibleYear, state.visibleMonth, 1).plusMonths(-1)
                        onStateChange(state.copy(visibleYear = previous.year, visibleMonth = previous.month))
                    },
                ) {
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = null, modifier = Modifier.size(24.dp))
                }
                Text(
                    text = formatFullMonth(state.visibleYear, state.visibleMonth, locale),
                    style = MoneyTrackerTypography.button.copy(fontWeight = FontWeight.SemiBold),
                    color = MtColors.TextPrimary,
                )
                MonthNavButton(
                    contentDescription = stringResource(R.string.date_time_picker_cd_next_month),
                    onClick = {
                        val next = TimePeriodDate(state.visibleYear, state.visibleMonth, 1).plusMonths(1)
                        onStateChange(state.copy(visibleYear = next.year, visibleMonth = next.month))
                    },
                ) {
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, modifier = Modifier.size(24.dp))
                }
            }
            WeekdayHeader()
            CalendarGrid(
                year = state.visibleYear,
                month = state.visibleMonth,
                selectedDate = state.selectedDate,
                onDateClick = { date ->
                    onStateChange(
                        state.copy(
                            selectedDate = date,
                            visibleYear = date.year,
                            visibleMonth = date.month,
                        )
                    )
                },
            )
        }
    }
}

@Composable
private fun MonthNavButton(
    contentDescription: String,
    onClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = tween(120),
        label = "dateTimeMonthNavScale",
    )
    Surface(
        onClick = onClick,
        modifier = Modifier
            .size(40.dp)
            .scale(scale)
            .semantics { this.contentDescription = contentDescription },
        shape = MtShapes.pill,
        color = MtColors.Muted.copy(alpha = 0.72f),
        contentColor = MtColors.TextSecondary,
        interactionSource = interactionSource,
    ) {
        Box(contentAlignment = Alignment.Center) {
            content()
        }
    }
}

@Composable
private fun WeekdayHeader() {
    Row(horizontalArrangement = Arrangement.spacedBy(MtSpacing.xxs)) {
        stringArrayResource(id = R.array.calendar_weekdays_short).forEach { day ->
            Text(
                text = day,
                style = MoneyTrackerTypography.smallCaption,
                color = MtColors.TextMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun CalendarGrid(
    year: Int,
    month: Int,
    selectedDate: TimePeriodDate,
    onDateClick: (TimePeriodDate) -> Unit,
) {
    val days = remember(year, month) { buildCalendarDays(year, month) }
    val today = remember { TimePeriodDate.today() }

    Column(verticalArrangement = Arrangement.spacedBy(MtSpacing.xxs)) {
        days.chunked(7).forEach { week ->
            Row(horizontalArrangement = Arrangement.spacedBy(MtSpacing.xxs)) {
                week.forEach { date ->
                    DateCell(
                        date = date,
                        inCurrentMonth = date.isSameMonth(year, month),
                        selected = date == selectedDate,
                        isToday = date == today,
                        onClick = { onDateClick(date) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun DateCell(
    date: TimePeriodDate,
    inCurrentMonth: Boolean,
    selected: Boolean,
    isToday: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = tween(120),
        label = "dateTimeDayScale",
    )
    val containerColor by animateColorAsState(
        targetValue = if (selected) MtColors.Primary else Color.Transparent,
        animationSpec = tween(160),
        label = "dateTimeDayContainer",
    )
    val textColor by animateColorAsState(
        targetValue = when {
            selected -> MtColors.TextPrimary
            !inCurrentMonth -> MtColors.TextMuted.copy(alpha = 0.42f)
            else -> MtColors.TextSecondary
        },
        animationSpec = tween(160),
        label = "dateTimeDayText",
    )

    Surface(
        onClick = onClick,
        modifier = modifier
            .height(40.dp)
            .scale(scale)
            .semantics { this.selected = selected },
        shape = MtShapes.medium,
        color = containerColor,
        border = if (isToday && !selected) BorderStroke(1.dp, MtColors.Primary.copy(alpha = 0.58f)) else null,
        interactionSource = interactionSource,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = date.day.toString(),
                style = MoneyTrackerTypography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                color = textColor,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun TimeCard(
    hour: Int,
    minute: Int,
    onTimeChange: (Int, Int) -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MtShapes.card,
        color = MtColors.SurfaceCardAlt.copy(alpha = 0.78f),
        border = BorderStroke(1.dp, MtColors.Stroke.copy(alpha = 0.42f)),
    ) {
        Column(
            modifier = Modifier.padding(MtSpacing.md),
            verticalArrangement = Arrangement.spacedBy(MtSpacing.md),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.date_time_picker_time),
                        style = MoneyTrackerTypography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MtColors.TextPrimary,
                    )
                    Text(
                        text = stringResource(R.string.date_time_picker_time_subtitle),
                        style = MoneyTrackerTypography.caption,
                        color = MtColors.TextSecondary.copy(alpha = 0.78f),
                    )
                }
                Text(
                    text = formatTime(hour, minute),
                    style = MoneyTrackerTypography.heading2.copy(fontWeight = FontWeight.SemiBold),
                    color = MtColors.Primary,
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(MtSpacing.md),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TimeStepper(
                    label = stringResource(R.string.date_time_picker_hour),
                    value = hour,
                    valueRange = 0..23,
                    onValueChange = { onTimeChange(it, minute) },
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = ":",
                    style = MoneyTrackerTypography.heading2,
                    color = MtColors.TextMuted,
                    modifier = Modifier.padding(top = 24.dp),
                )
                TimeStepper(
                    label = stringResource(R.string.date_time_picker_minute),
                    value = minute,
                    valueRange = 0..59,
                    onValueChange = { onTimeChange(hour, it) },
                    modifier = Modifier.weight(1f),
                )
            }
            MinuteQuickChips(
                selectedMinute = minute,
                onMinuteSelected = { onTimeChange(hour, it) },
            )
            QuickTimeChips(
                onTimeSelected = { selectedHour, selectedMinute ->
                    onTimeChange(selectedHour, selectedMinute)
                },
            )
        }
    }
}

@Composable
private fun TimeStepper(
    label: String,
    value: Int,
    valueRange: IntRange,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = MtShapes.large,
        color = MtColors.Muted.copy(alpha = 0.42f),
        border = BorderStroke(1.dp, MtColors.Stroke.copy(alpha = 0.32f)),
    ) {
        Column(
            modifier = Modifier.padding(MtSpacing.sm),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(MtSpacing.xs),
        ) {
            Text(
                text = label,
                style = MoneyTrackerTypography.smallCaption.copy(fontWeight = FontWeight.Bold),
                color = MtColors.TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            StepperButton(
                contentDescription = stringResource(R.string.date_time_picker_increase, label),
                onClick = { onValueChange(value.incrementWrapped(valueRange)) },
            ) {
                Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = null, modifier = Modifier.size(22.dp))
            }
            Text(
                text = value.toString().padStart(2, '0'),
                style = MoneyTrackerTypography.heading2.copy(fontWeight = FontWeight.SemiBold),
                color = MtColors.TextPrimary,
            )
            StepperButton(
                contentDescription = stringResource(R.string.date_time_picker_decrease, label),
                onClick = { onValueChange(value.decrementWrapped(valueRange)) },
            ) {
                Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, modifier = Modifier.size(22.dp))
            }
        }
    }
}

@Composable
private fun StepperButton(
    contentDescription: String,
    onClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    Surface(
        onClick = onClick,
        modifier = Modifier
            .size(width = 52.dp, height = 34.dp)
            .semantics { this.contentDescription = contentDescription },
        shape = MtShapes.pill,
        color = MtColors.SurfaceCard.copy(alpha = 0.74f),
        contentColor = MtColors.TextSecondary,
    ) {
        Box(contentAlignment = Alignment.Center) {
            content()
        }
    }
}

@Composable
private fun MinuteQuickChips(
    selectedMinute: Int,
    onMinuteSelected: (Int) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm),
    ) {
        listOf(0, 15, 30, 45).forEach { minute ->
            DateTimeChip(
                text = ":${minute.toString().padStart(2, '0')}",
                selected = selectedMinute == minute,
                onClick = { onMinuteSelected(minute) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun QuickTimeChips(
    onTimeSelected: (Int, Int) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm),
    ) {
        QuickTimeOption.entries.forEach { option ->
            DateTimeChip(
                text = stringResource(option.labelRes),
                selected = false,
                onClick = { onTimeSelected(option.hour, option.minute) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun DateTimeChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val containerColor by animateColorAsState(
        targetValue = if (selected) MtColors.Primary.copy(alpha = 0.82f) else MtColors.Muted.copy(alpha = 0.38f),
        animationSpec = tween(160),
        label = "dateTimeChipContainer",
    )
    Surface(
        onClick = onClick,
        modifier = modifier.height(36.dp),
        shape = MtShapes.pill,
        color = containerColor,
        border = BorderStroke(
            1.dp,
            if (selected) MtColors.Primary.copy(alpha = 0.68f) else MtColors.Stroke.copy(alpha = 0.28f),
        ),
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = MtSpacing.sm)) {
            Text(
                text = text,
                style = MoneyTrackerTypography.caption.copy(fontWeight = FontWeight.SemiBold),
                color = if (selected) MtColors.TextPrimary else MtColors.TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun DateTimeFooter(
    onCancelClick: () -> Unit,
    onApplyClick: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(MtSpacing.md),
    ) {
        OutlinedButton(
            onClick = onCancelClick,
            modifier = Modifier
                .weight(0.85f)
                .height(50.dp),
            shape = MtShapes.large,
            border = BorderStroke(1.dp, MtColors.Stroke.copy(alpha = 0.7f)),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = MtColors.SurfaceCard.copy(alpha = 0.74f),
                contentColor = MtColors.TextPrimary,
            ),
            contentPadding = ButtonDefaults.ContentPadding,
        ) {
            Text(text = stringResource(R.string.date_time_picker_cancel), style = MoneyTrackerTypography.button)
        }
        Button(
            onClick = onApplyClick,
            modifier = Modifier
                .weight(1.35f)
                .height(50.dp),
            shape = MtShapes.large,
            colors = ButtonDefaults.buttonColors(
                containerColor = MtColors.Primary,
                contentColor = MtColors.TextPrimary,
            ),
            contentPadding = ButtonDefaults.ContentPadding,
        ) {
            Text(
                text = stringResource(R.string.date_time_picker_apply),
                style = MoneyTrackerTypography.button,
                modifier = Modifier.padding(horizontal = MtSpacing.md),
            )
        }
    }
}

private data class DateTimePickerState(
    val selectedDate: TimePeriodDate,
    val visibleYear: Int,
    val visibleMonth: Int,
    val hour: Int,
    val minute: Int,
) {
    companion object {
        fun from(selection: DateTimePickerResult): DateTimePickerState {
            return DateTimePickerState(
                selectedDate = selection.date,
                visibleYear = selection.date.year,
                visibleMonth = selection.date.month,
                hour = selection.hour.coerceIn(0, 23),
                minute = selection.minute.coerceIn(0, 59),
            )
        }
    }
}

private enum class QuickTimeOption(
    val labelRes: Int,
    val hour: Int,
    val minute: Int,
) {
    Morning(R.string.date_time_picker_morning, 8, 0),
    Noon(R.string.date_time_picker_noon, 12, 0),
    Evening(R.string.date_time_picker_evening, 18, 0),
}

private fun Int.incrementWrapped(range: IntRange): Int {
    return if (this >= range.last) range.first else this + 1
}

private fun Int.decrementWrapped(range: IntRange): Int {
    return if (this <= range.first) range.last else this - 1
}

private fun buildCalendarDays(year: Int, month: Int): List<TimePeriodDate> {
    val firstDayIndex = TimePeriodDate.firstDayOfWeekIndex(year, month)
    val daysInMonth = TimePeriodDate.daysInMonth(year, month)
    val currentMonthDays = (1..daysInMonth).map { day ->
        TimePeriodDate(year = year, month = month, day = day)
    }
    val previousAnchor = TimePeriodDate(year, month, 1).plusMonths(-1)
    val previousMonthDays = TimePeriodDate.daysInMonth(previousAnchor.year, previousAnchor.month)
    val previousDays = (firstDayIndex downTo 1).map { offset ->
        TimePeriodDate(previousAnchor.year, previousAnchor.month, previousMonthDays - offset + 1)
    }
    val nextAnchor = TimePeriodDate(year, month, 1).plusMonths(1)
    val nextDaysNeeded = 42 - previousDays.size - currentMonthDays.size
    val nextDays = (1..nextDaysNeeded).map { day ->
        TimePeriodDate(nextAnchor.year, nextAnchor.month, day)
    }
    return previousDays + currentMonthDays + nextDays
}

private fun formatFullMonth(year: Int, month: Int, locale: Locale): String {
    val monthName = DateFormatSymbols.getInstance(locale).months.getOrNull(month - 1).orEmpty()
    return "$monthName $year"
}

private fun formatDate(date: TimePeriodDate, locale: Locale): String {
    val monthName = DateFormatSymbols.getInstance(locale).shortMonths.getOrNull(date.month - 1).orEmpty()
    return "$monthName ${date.day}, ${date.year}"
}

private fun formatTime(hour: Int, minute: Int): String {
    val calendar = Calendar.getInstance(Locale.US).apply {
        clear()
        set(Calendar.HOUR_OF_DAY, hour)
        set(Calendar.MINUTE, minute)
    }
    return java.text.SimpleDateFormat("hh:mm a", Locale.US).format(calendar.time)
}
