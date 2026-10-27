package com.buildsol.sakhicare.domain.model

import java.time.LocalDate

enum class DayType { PERIOD, SPOTTING, NOT_PERIOD }


data class DayLog(
    val date: LocalDate,
    val type: DayType,
)

data class CycleSettings(
    val averageCycleLengthDays: Int = 28,
    val averagePeriodLengthDays: Int = 5,
)
