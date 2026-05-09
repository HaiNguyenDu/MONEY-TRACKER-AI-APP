package com.example.moneytrackerai.shared.component.timeperiod

import java.text.DateFormatSymbols
import java.util.Locale

internal data class TimePeriodPickerState(
    val activeTab: TimePeriodPickerTab,
    val visibleYear: Int,
    val visibleMonth: Int,
    val yearPageStart: Int,
    val startDate: TimePeriodDate?,
    val endDate: TimePeriodDate?,
    val selectedMonthYear: Int,
    val selectedMonth: Int,
    val showAmounts: Boolean,
)

internal fun initialPickerState(
    mode: TimePeriodPickerMode,
    initialSelection: TimePeriodSelection?,
): TimePeriodPickerState {
    val today = TimePeriodDate.today()
    return when (mode) {
        TimePeriodPickerMode.DateRange -> {
            val range = initialSelection as? TimePeriodSelection.DateRange
            val startDate = range?.startDate ?: today
            val endDate = range?.endDate ?: startDate
            val anchorDate = startDate
            TimePeriodPickerState(
                activeTab = TimePeriodPickerTab.Day,
                visibleYear = anchorDate.year,
                visibleMonth = anchorDate.month,
                yearPageStart = anchorDate.year - 6,
                startDate = startDate,
                endDate = endDate,
                selectedMonthYear = today.year,
                selectedMonth = today.month,
                showAmounts = true,
            )
        }

        TimePeriodPickerMode.Month -> {
            val month = initialSelection as? TimePeriodSelection.Month
            TimePeriodPickerState(
                activeTab = TimePeriodPickerTab.Month,
                visibleYear = month?.year ?: today.year,
                visibleMonth = month?.month ?: today.month,
                yearPageStart = (month?.year ?: today.year) - 6,
                startDate = null,
                endDate = null,
                selectedMonthYear = month?.year ?: today.year,
                selectedMonth = month?.month ?: today.month,
                showAmounts = true,
            )
        }
    }
}

internal fun monthName(month: Int, locale: Locale, short: Boolean = false): String {
    val names = if (short) {
        DateFormatSymbols.getInstance(locale).shortMonths
    } else {
        DateFormatSymbols.getInstance(locale).months
    }
    return names.getOrNull(month - 1).orEmpty()
}

internal fun formatFullMonth(year: Int, month: Int, locale: Locale): String {
    return "${monthName(month, locale)} $year"
}

internal fun formatDate(date: TimePeriodDate, locale: Locale, includeYear: Boolean = true): String {
    val month = monthName(date.month, locale, short = true)
    return if (includeYear) {
        "$month ${date.day}, ${date.year}"
    } else {
        "$month ${date.day}"
    }
}

internal fun formatDateRange(startDate: TimePeriodDate, endDate: TimePeriodDate, locale: Locale): String {
    return if (startDate == endDate) {
        formatDate(startDate, locale)
    } else if (startDate.year == endDate.year) {
        "${formatDate(startDate, locale, includeYear = false)} - ${formatDate(endDate, locale)}"
    } else {
        "${formatDate(startDate, locale)} - ${formatDate(endDate, locale)}"
    }
}
