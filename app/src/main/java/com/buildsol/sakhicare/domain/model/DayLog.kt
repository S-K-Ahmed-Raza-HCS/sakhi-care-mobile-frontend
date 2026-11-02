package com.buildsol.sakhicare.domain.model

enum class DayType { PERIOD, SPOTTING, NOT_PERIOD }


data class DayLog(
    val startDateMillis: Long,
    val type: DayType,
)

data class CycleSettings(
    val averageCycleLengthDays: Int = 28,
    val averagePeriodLengthDays: Int = 5,
)
