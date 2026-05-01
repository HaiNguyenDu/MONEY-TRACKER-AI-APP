package com.example.moneytrackerai.feature.transaction.domain.model

import java.text.DateFormatSymbols
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

data class TransactionPeriod(
    val year: Int,
    val month: Int,
) {
    fun previousMonth(): TransactionPeriod = addMonths(-1)

    fun nextMonth(): TransactionPeriod = addMonths(1)

    fun displayLabel(locale: Locale = Locale.ENGLISH): String {
        val monthName = DateFormatSymbols.getInstance(locale).months.getOrNull(month - 1).orEmpty()
        return "$monthName $year"
    }

    fun startDateIso(): String {
        return calendarFor(day = 1, hour = 0, minute = 0, second = 0, millisecond = 0).toIsoString()
    }

    fun endDateIso(): String {
        val calendar = calendarFor(day = 1, hour = 23, minute = 59, second = 59, millisecond = 999)
        calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH))
        return calendar.toIsoString()
    }

    private fun addMonths(amount: Int): TransactionPeriod {
        val calendar = calendarFor(day = 1, hour = 0, minute = 0, second = 0, millisecond = 0)
        calendar.add(Calendar.MONTH, amount)
        return TransactionPeriod(
            year = calendar.get(Calendar.YEAR),
            month = calendar.get(Calendar.MONTH) + 1,
        )
    }

    private fun calendarFor(
        day: Int,
        hour: Int,
        minute: Int,
        second: Int,
        millisecond: Int,
    ): Calendar {
        return Calendar.getInstance(UtcTimeZone, Locale.US).apply {
            clear()
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, second)
            set(Calendar.MILLISECOND, millisecond)
        }
    }

    private fun Calendar.toIsoString(): String {
        return "%04d-%02d-%02dT%02d:%02d:%02d.%03dZ".format(
            Locale.US,
            get(Calendar.YEAR),
            get(Calendar.MONTH) + 1,
            get(Calendar.DAY_OF_MONTH),
            get(Calendar.HOUR_OF_DAY),
            get(Calendar.MINUTE),
            get(Calendar.SECOND),
            get(Calendar.MILLISECOND),
        )
    }

    companion object {
        private val UtcTimeZone: TimeZone = TimeZone.getTimeZone("UTC")

        fun current(): TransactionPeriod {
            val calendar = Calendar.getInstance()
            return TransactionPeriod(
                year = calendar.get(Calendar.YEAR),
                month = calendar.get(Calendar.MONTH) + 1,
            )
        }
    }
}
