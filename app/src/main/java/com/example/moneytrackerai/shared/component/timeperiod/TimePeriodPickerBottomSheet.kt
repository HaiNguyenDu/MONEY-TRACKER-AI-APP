package com.example.moneytrackerai.shared.component.timeperiod

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.designsystem.MoneyTrackerTypography
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtShapes
import com.example.moneytrackerai.core.designsystem.MtSpacing
import com.example.moneytrackerai.core.designsystem.MtTheme
import java.util.Locale
import androidx.compose.ui.platform.LocalLocale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimePeriodPickerBottomSheet(
    visible: Boolean,
    mode: TimePeriodPickerMode,
    initialSelection: TimePeriodSelection? = null,
    onDismissRequest: () -> Unit,
    onApply: (TimePeriodPickerResult) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (!visible) return

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var pickerState by remember(mode, initialSelection) {
        mutableStateOf(initialPickerState(mode, initialSelection))
    }
    val locale = LocalConfiguration.current.locales[0] ?: LocalLocale.current.platformLocale

    LaunchedEffect(visible, mode, initialSelection) {
        if (visible) {
            pickerState = initialPickerState(mode, initialSelection)
        }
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
        TimePeriodPickerContent(
            mode = mode,
            pickerState = pickerState,
            locale = locale,
            onStateChange = { pickerState = it },
            onDismissRequest = onDismissRequest,
            onClear = {
                pickerState = when (mode) {
                    TimePeriodPickerMode.DateRange -> pickerState.copy(
                        activeTab = TimePeriodPickerTab.Day,
                        startDate = null,
                        endDate = null,
                    )

                    TimePeriodPickerMode.Month -> initialPickerState(mode, initialSelection)
                }
                onClear()
            },
            onApply = {
                when (mode) {
                    TimePeriodPickerMode.DateRange -> {
                        val startDate = pickerState.startDate
                        val endDate = pickerState.endDate
                        if (startDate != null && endDate != null) {
                            onApply(
                                TimePeriodPickerResult.DateRange(
                                    startDate = minOf(startDate, endDate),
                                    endDate = maxOf(startDate, endDate),
                                ),
                            )
                        }
                    }

                    TimePeriodPickerMode.Month -> {
                        onApply(
                            TimePeriodPickerResult.Month(
                                year = pickerState.selectedMonthYear,
                                month = pickerState.selectedMonth,
                            ),
                        )
                    }
                }
            },
        )
    }
}

@Composable
private fun TimePeriodPickerContent(
    mode: TimePeriodPickerMode,
    pickerState: TimePeriodPickerState,
    locale: Locale,
    onStateChange: (TimePeriodPickerState) -> Unit,
    onDismissRequest: () -> Unit,
    onClear: () -> Unit,
    onApply: () -> Unit,
) {
    val title = when (mode) {
        TimePeriodPickerMode.DateRange -> stringResource(R.string.time_period_select_date_range)
        TimePeriodPickerMode.Month -> stringResource(R.string.time_period_select_month)
    }
    val subtitle = when (mode) {
        TimePeriodPickerMode.DateRange -> stringResource(R.string.time_period_choose_one_day_or_range)
        TimePeriodPickerMode.Month -> stringResource(R.string.time_period_choose_month_to_review)
    }
    val tabs = when (mode) {
        TimePeriodPickerMode.DateRange -> listOf(
            TimePeriodPickerTab.Day,
            TimePeriodPickerTab.Month,
            TimePeriodPickerTab.Year,
        )

        TimePeriodPickerMode.Month -> listOf(
            TimePeriodPickerTab.Month,
            TimePeriodPickerTab.Year,
        )
    }
    val labels = mapOf(
        TimePeriodPickerTab.Day to stringResource(R.string.time_period_day),
        TimePeriodPickerTab.Month to stringResource(R.string.time_period_month),
        TimePeriodPickerTab.Year to stringResource(R.string.time_period_year),
    )
    val applyEnabled = when (mode) {
        TimePeriodPickerMode.DateRange -> pickerState.startDate != null && pickerState.endDate != null
        TimePeriodPickerMode.Month -> true
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.92f),
        shape = MtShapes.xLarge,
        color = MtColors.SurfaceCard,
        border = BorderStroke(1.dp, MtColors.Stroke.copy(alpha = 0.48f)),
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MtColors.SurfaceCard.copy(alpha = 0.98f),
                            MtColors.SurfaceCardAlt.copy(alpha = 0.98f),
                            MtColors.Background.copy(alpha = 0.98f),
                        ),
                    ),
                )
                .navigationBarsPadding()
                .padding(
                    PaddingValues(
                        start = MtSpacing.xl,
                        top = MtSpacing.md,
                        end = MtSpacing.xl,
                        bottom = MtSpacing.xl,
                    ),
                ),
            verticalArrangement = Arrangement.spacedBy(MtSpacing.md),
        ) {
            TimePeriodPickerHeader(
                title = title,
                subtitle = subtitle,
                closeContentDescription = stringResource(R.string.time_period_cd_close),
                onDismissRequest = onDismissRequest,
            )
            TimePeriodPickerTabs(
                tabs = tabs,
                selectedTab = pickerState.activeTab,
                labels = labels,
                onTabSelected = { selectedTab ->
                    onStateChange(pickerState.copy(activeTab = selectedTab))
                },
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(MtSpacing.md),
            ) {
                AnimatedContent(
                    targetState = pickerState.activeTab,
                    transitionSpec = {
                        (fadeIn(tween(220)) + slideInVertically(tween(220)) { it / 10 })
                            .togetherWith(fadeOut(tween(160)) + slideOutVertically(tween(160)) { -it / 12 })
                            .using(SizeTransform(clip = false))
                    },
                    label = "timePeriodPickerTabContent",
                ) { tab ->
                    when (tab) {
                        TimePeriodPickerTab.Day -> DateRangeCalendar(
                            year = pickerState.visibleYear,
                            month = pickerState.visibleMonth,
                            startDate = pickerState.startDate,
                            endDate = pickerState.endDate,
                            showAmounts = pickerState.showAmounts,
                            locale = locale,
                            previousContentDescription = stringResource(R.string.time_period_cd_previous_month),
                            nextContentDescription = stringResource(R.string.time_period_cd_next_month),
                            onPreviousMonthClick = {
                                val date = TimePeriodDate(
                                    pickerState.visibleYear,
                                    pickerState.visibleMonth,
                                    1,
                                ).plusMonths(-1)
                                onStateChange(
                                    pickerState.copy(
                                        visibleYear = date.year,
                                        visibleMonth = date.month,
                                        yearPageStart = date.year - 6,
                                    ),
                                )
                            },
                            onNextMonthClick = {
                                val date = TimePeriodDate(
                                    pickerState.visibleYear,
                                    pickerState.visibleMonth,
                                    1,
                                ).plusMonths(1)
                                onStateChange(
                                    pickerState.copy(
                                        visibleYear = date.year,
                                        visibleMonth = date.month,
                                        yearPageStart = date.year - 6,
                                    ),
                                )
                            },
                            onDateClick = { date ->
                                onStateChange(pickerState.selectDate(date))
                            },
                        )

                        TimePeriodPickerTab.Month -> MonthGrid(
                            year = when (mode) {
                                TimePeriodPickerMode.DateRange -> pickerState.visibleYear
                                TimePeriodPickerMode.Month -> pickerState.selectedMonthYear
                            },
                            selectedMonth = when (mode) {
                                TimePeriodPickerMode.DateRange -> pickerState.visibleMonth
                                TimePeriodPickerMode.Month -> pickerState.selectedMonth
                            },
                            showAmounts = pickerState.showAmounts,
                            locale = locale,
                            previousContentDescription = stringResource(R.string.time_period_cd_previous_year),
                            nextContentDescription = stringResource(R.string.time_period_cd_next_year),
                            onPreviousYearClick = {
                                onStateChange(pickerState.changeYear(mode, -1))
                            },
                            onNextYearClick = {
                                onStateChange(pickerState.changeYear(mode, 1))
                            },
                            onMonthClick = { month ->
                                onStateChange(pickerState.selectMonth(mode, month))
                            },
                        )

                        TimePeriodPickerTab.Year -> YearGrid(
                            selectedYear = when (mode) {
                                TimePeriodPickerMode.DateRange -> pickerState.visibleYear
                                TimePeriodPickerMode.Month -> pickerState.selectedMonthYear
                            },
                            pageStartYear = pickerState.yearPageStart,
                            previousContentDescription = stringResource(R.string.time_period_cd_previous_year_range),
                            nextContentDescription = stringResource(R.string.time_period_cd_next_year_range),
                            onPreviousPageClick = {
                                onStateChange(pickerState.copy(yearPageStart = pickerState.yearPageStart - 12))
                            },
                            onNextPageClick = {
                                onStateChange(pickerState.copy(yearPageStart = pickerState.yearPageStart + 12))
                            },
                            onYearClick = { year ->
                                onStateChange(pickerState.selectYear(mode, year))
                            },
                        )
                    }
                }
                TimePeriodAmountHint(
                    showAmounts = pickerState.showAmounts,
                    label = stringResource(R.string.time_period_show_amounts),
                    onShowAmountsChange = { checked ->
                        onStateChange(pickerState.copy(showAmounts = checked))
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
                SelectedSummary(
                    mode = mode,
                    pickerState = pickerState,
                    locale = locale,
                )
            }
            TimePeriodPickerFooter(
                clearText = stringResource(R.string.time_period_clear),
                applyText = stringResource(R.string.time_period_apply),
                applyEnabled = applyEnabled,
                onClear = onClear,
                onApply = onApply,
            )
        }
    }
}

@Composable
private fun SelectedSummary(
    mode: TimePeriodPickerMode,
    pickerState: TimePeriodPickerState,
    locale: Locale,
    modifier: Modifier = Modifier,
) {
    val text = when (mode) {
        TimePeriodPickerMode.DateRange -> {
            val startDate = pickerState.startDate
            val endDate = pickerState.endDate
            if (startDate == null || endDate == null) {
                stringResource(R.string.time_period_no_date_selected)
            } else if (startDate == endDate) {
                stringResource(R.string.time_period_selected_date, formatDate(startDate, locale))
            } else {
                stringResource(
                    R.string.time_period_selected_range,
                    formatDateRange(minOf(startDate, endDate), maxOf(startDate, endDate), locale),
                )
            }
        }

        TimePeriodPickerMode.Month -> stringResource(
            R.string.time_period_selected_month,
            formatFullMonth(pickerState.selectedMonthYear, pickerState.selectedMonth, locale),
        )
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp),
        shape = MtShapes.pill,
        color = MtColors.SurfaceCardAlt,
        border = BorderStroke(1.dp, MtColors.Stroke.copy(alpha = 0.35f)),
    ) {
        Text(
            text = text,
            style = MoneyTrackerTypography.bodySmall,
            color = MtColors.TextPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = MtSpacing.md, vertical = MtSpacing.sm),
        )
    }
}

private fun TimePeriodPickerState.selectDate(date: TimePeriodDate): TimePeriodPickerState {
    val start = startDate
    val end = endDate
    return if (start == null || end == null || start != end) {
        copy(
            startDate = date,
            endDate = date,
            visibleYear = date.year,
            visibleMonth = date.month,
            yearPageStart = date.year - 6,
        )
    } else {
        val newStart = minOf(start, date)
        val newEnd = maxOf(start, date)
        copy(
            startDate = newStart,
            endDate = newEnd,
            visibleYear = date.year,
            visibleMonth = date.month,
            yearPageStart = date.year - 6,
        )
    }
}

private fun TimePeriodPickerState.changeYear(
    mode: TimePeriodPickerMode,
    delta: Int,
): TimePeriodPickerState {
    return when (mode) {
        TimePeriodPickerMode.DateRange -> copy(
            visibleYear = visibleYear + delta,
            yearPageStart = visibleYear + delta - 6,
        )

        TimePeriodPickerMode.Month -> copy(
            selectedMonthYear = selectedMonthYear + delta,
            yearPageStart = selectedMonthYear + delta - 6,
        )
    }
}

private fun TimePeriodPickerState.selectMonth(
    mode: TimePeriodPickerMode,
    month: Int,
): TimePeriodPickerState {
    return when (mode) {
        TimePeriodPickerMode.DateRange -> copy(
            visibleMonth = month,
            activeTab = TimePeriodPickerTab.Day,
        )

        TimePeriodPickerMode.Month -> copy(selectedMonth = month)
    }
}

private fun TimePeriodPickerState.selectYear(
    mode: TimePeriodPickerMode,
    year: Int,
): TimePeriodPickerState {
    return when (mode) {
        TimePeriodPickerMode.DateRange -> copy(
            visibleYear = year,
            yearPageStart = year - 6,
            activeTab = TimePeriodPickerTab.Month,
        )

        TimePeriodPickerMode.Month -> copy(
            selectedMonthYear = year,
            yearPageStart = year - 6,
            activeTab = TimePeriodPickerTab.Month,
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF11122C)
@Composable
private fun TimePeriodPickerDateRangePreview() {
    MtTheme {
        TimePeriodPickerContent(
            mode = TimePeriodPickerMode.DateRange,
            pickerState = initialPickerState(
                mode = TimePeriodPickerMode.DateRange,
                initialSelection = TimePeriodSelection.DateRange(
                    startDate = TimePeriodDate(2026, 4, 12),
                    endDate = TimePeriodDate(2026, 4, 18),
                ),
            ),
            locale = Locale.US,
            onStateChange = {},
            onDismissRequest = {},
            onClear = {},
            onApply = {},
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF11122C)
@Composable
private fun TimePeriodPickerMonthPreview() {
    MtTheme {
        TimePeriodPickerContent(
            mode = TimePeriodPickerMode.Month,
            pickerState = initialPickerState(
                mode = TimePeriodPickerMode.Month,
                initialSelection = TimePeriodSelection.Month(year = 2026, month = 4),
            ),
            locale = Locale.US,
            onStateChange = {},
            onDismissRequest = {},
            onClear = {},
            onApply = {},
        )
    }
}
