package com.example.moneytrackerai.shared.component.timeperiod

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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.designsystem.MoneyTrackerTypography
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtShapes
import com.example.moneytrackerai.core.designsystem.MtSpacing
import java.util.Locale

@Composable
internal fun DateRangeCalendar(
    year: Int,
    month: Int,
    startDate: TimePeriodDate?,
    endDate: TimePeriodDate?,
    showAmounts: Boolean,
    locale: Locale,
    previousContentDescription: String,
    nextContentDescription: String,
    onPreviousMonthClick: () -> Unit,
    onNextMonthClick: () -> Unit,
    onDateClick: (TimePeriodDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MtShapes.card,
        color = MtColors.SurfaceCardAlt.copy(alpha = 0.76f),
        border = BorderStroke(1.dp, MtColors.Stroke.copy(alpha = 0.42f)),
    ) {
        Column(
            modifier = Modifier.padding(MtSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(MtSpacing.sm),
        ) {
            TimePeriodNavigationHeader(
                title = formatFullMonth(year, month, locale),
                previousContentDescription = previousContentDescription,
                nextContentDescription = nextContentDescription,
                onPreviousClick = onPreviousMonthClick,
                onNextClick = onNextMonthClick,
            )
            CalendarWeekdayHeader()
            CalendarGrid(
                year = year,
                month = month,
                startDate = startDate,
                endDate = endDate,
                showAmounts = showAmounts,
                onDateClick = onDateClick,
            )
        }
    }
}

@Composable
private fun CalendarWeekdayHeader() {
    val weekdays = stringArrayResource(id = R.array.calendar_weekdays_short)
    Row(horizontalArrangement = Arrangement.spacedBy(MtSpacing.xxs)) {
        weekdays.forEach { day ->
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
    startDate: TimePeriodDate?,
    endDate: TimePeriodDate?,
    showAmounts: Boolean,
    onDateClick: (TimePeriodDate) -> Unit,
) {
    val days = remember(year, month) { buildCalendarDays(year, month) }
    val today = remember { TimePeriodDate.today() }

    Column(verticalArrangement = Arrangement.spacedBy(MtSpacing.xxs)) {
        days.chunked(7).forEach { week ->
            Row(horizontalArrangement = Arrangement.spacedBy(MtSpacing.xxs)) {
                week.forEach { date ->
                    val selectedStart = date == startDate
                    val selectedEnd = date == endDate && endDate != startDate
                    val selectedSingle = date == startDate && startDate == endDate
                    val selectedEdge = selectedStart || selectedEnd || selectedSingle
                    val inRange = startDate != null &&
                        endDate != null &&
                        date >= minOf(startDate, endDate) &&
                        date <= maxOf(startDate, endDate)
                    CalendarDayCell(
                        date = date,
                        inCurrentMonth = date.isSameMonth(year, month),
                        selectedEdge = selectedEdge,
                        inRange = inRange,
                        isToday = date == today,
                        showAmount = showAmounts && date.isSameMonth(year, month),
                        onClick = { onDateClick(date) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun CalendarDayCell(
    date: TimePeriodDate,
    inCurrentMonth: Boolean,
    selectedEdge: Boolean,
    inRange: Boolean,
    isToday: Boolean,
    showAmount: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = tween(durationMillis = 120),
        label = "calendarDayScale",
    )
    val containerColor by animateColorAsState(
        targetValue = when {
            selectedEdge -> MtColors.Primary
            inRange -> MtColors.Primary.copy(alpha = 0.22f)
            else -> MtColors.Transparent
        },
        animationSpec = tween(durationMillis = 180),
        label = "calendarDayContainer",
    )
    val textColor by animateColorAsState(
        targetValue = when {
            selectedEdge -> MtColors.TextPrimary
            !inCurrentMonth -> MtColors.TextMuted.copy(alpha = 0.42f)
            inRange -> MtColors.TextPrimary
            else -> MtColors.TextSecondary
        },
        animationSpec = tween(durationMillis = 180),
        label = "calendarDayText",
    )

    Surface(
        onClick = onClick,
        modifier = modifier
            .height(42.dp)
            .scale(scale)
            .semantics { selected = selectedEdge },
        shape = MtShapes.medium,
        color = containerColor,
        border = if (isToday && !selectedEdge) {
            BorderStroke(1.dp, MtColors.Primary.copy(alpha = 0.62f))
        } else {
            null
        },
        interactionSource = interactionSource,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(vertical = 2.dp),
        ) {
            Text(
                text = date.day.toString(),
                style = MoneyTrackerTypography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                color = textColor,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(1.dp))
            AmountMiniText(
                date = date,
                visible = showAmount && mockDayAmount(date) != null && !selectedEdge,
            )
        }
    }
}

@Composable
private fun AmountMiniText(
    date: TimePeriodDate,
    visible: Boolean,
) {
    val amount = mockDayAmount(date)
    if (visible && amount != null) {
        Text(
            text = amount.label,
            style = MoneyTrackerTypography.smallCaption,
            color = amount.color,
            textAlign = TextAlign.Center,
        )
    } else {
        Box(modifier = Modifier.size(width = 1.dp, height = 12.dp))
    }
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

private data class MockAmount(
    val label: String,
    val color: Color,
)

private fun mockDayAmount(date: TimePeriodDate): MockAmount? {
    return when (date.day) {
        3, 15, 24 -> MockAmount("-12k", MtColors.SecondaryAccent)
        12, 20 -> MockAmount("+43k", MtColors.Success)
        else -> null
    }
}
