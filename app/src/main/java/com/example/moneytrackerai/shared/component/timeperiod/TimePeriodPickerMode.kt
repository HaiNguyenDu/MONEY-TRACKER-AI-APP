package com.example.moneytrackerai.shared.component.timeperiod

enum class TimePeriodPickerMode {
    DateRange,
    Month,
}

sealed interface TimePeriodPickerTab {
    data object Day : TimePeriodPickerTab
    data object Month : TimePeriodPickerTab
    data object Year : TimePeriodPickerTab
}
