package com.buildsol.sakhicare.domain.model

import java.time.LocalDate

enum class DayType { PERIOD, SPOTTING, NOT_PERIOD }

/**
 * One answer from the user for one calendar day (local date).
 * No DayLog for a date = never answered (unknown), which is NOT the same as NOT_PERIOD.
 * Estimates are never stored: they are derived by CycleCalculator.
 */
data class DayLog(
    val date: LocalDate,
    val type: DayType,
)

/** Profile settings the user typed in. Used until there is enough logged history. */
data class CycleSettings(
    val averageCycleLengthDays: Int = 28,
    val averagePeriodLengthDays: Int = 5,
)
