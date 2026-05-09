package com.example.moneytrackerai.shared.component.timeperiod

import androidx.compose.runtime.Immutable
import java.util.Calendar

@Immutable
data class TimePeriodDate(
    val year: Int,
    val month: Int,
    val day: Int,
) : Comparable<TimePeriodDate> {

    override fun compareTo(other: TimePeriodDate): Int {
        return compareValuesBy(this, other, TimePeriodDate::year, TimePeriodDate::month, TimePeriodDate::day)
    }

    fun isSameMonth(year: Int, month: Int): Boolean = this.year == year && this.month == month

    fun plusMonths(amount: Int): TimePeriodDate {
        val calendar = toCalendar()
        calendar.add(Calendar.MONTH, amount)
        return calendar.toTimePeriodDate()
    }

    fun toCalendar(): Calendar {
        return Calendar.getInstance().apply {
            clear()
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, day)
        }
    }

    companion object {
        fun today(): TimePeriodDate = Calendar.getInstance().toTimePeriodDate()

        fun daysInMonth(year: Int, month: Int): Int {
            return Calendar.getInstance().apply {
                clear()
                set(Calendar.YEAR, year)
                set(Calendar.MONTH, month - 1)
                set(Calendar.DAY_OF_MONTH, 1)
            }.getActualMaximum(Calendar.DAY_OF_MONTH)
        }

        fun firstDayOfWeekIndex(year: Int, month: Int): Int {
            val calendar = Calendar.getInstance().apply {
                clear()
                firstDayOfWeek = Calendar.SUNDAY
                set(Calendar.YEAR, year)
                set(Calendar.MONTH, month - 1)
                set(Calendar.DAY_OF_MONTH, 1)
            }
            return calendar.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY
        }
    }
}

sealed interface TimePeriodSelection {
    data class DateRange(
        val startDate: TimePeriodDate?,
        val endDate: TimePeriodDate?,
    ) : TimePeriodSelection

    data class Month(
        val year: Int,
        val month: Int,
    ) : TimePeriodSelection
}

sealed interface TimePeriodPickerResult {
    data class DateRange(
        val startDate: TimePeriodDate,
        val endDate: TimePeriodDate,
    ) : TimePeriodPickerResult

    data class Month(
        val year: Int,
        val month: Int,
    ) : TimePeriodPickerResult
}

internal fun Calendar.toTimePeriodDate(): TimePeriodDate {
    return TimePeriodDate(
        year = get(Calendar.YEAR),
        month = get(Calendar.MONTH) + 1,
        day = get(Calendar.DAY_OF_MONTH),
    )
}
