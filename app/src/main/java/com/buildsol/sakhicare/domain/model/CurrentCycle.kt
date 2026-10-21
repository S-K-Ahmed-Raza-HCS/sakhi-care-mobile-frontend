package com.buildsol.sakhicare.domain.model

import java.time.LocalDate

/** Input: the cycle the user is currently in. Null from the repository = no period logged at all. */
data class CurrentCycle(
    val startDate: LocalDate,
    val cycleLengthDays: Int,
    val periodLengthDays: Int,
)

enum class CyclePhase { Regular, Period, Fertile, Overdue }

/** Cycle-day numbers are 1-based. [start]/[end] are inclusive. */
data class FertileWindow(
    val start: LocalDate,
    val end: LocalDate,
    val startDay: Int,
    val endDay: Int,
)

sealed interface CycleStatus {
    data object Empty : CycleStatus

    data class Active(
        val cycleDay: Int,                 // can exceed cycleLengthDays when the period is late
        val cycleLengthDays: Int,
        val periodLengthDays: Int,
        val phase: CyclePhase,
        val daysUntilNextPeriod: Int,      // 0 = due today, negative = late
        val fertileWindow: FertileWindow?, // null when the user has the fertile window turned off
    ) : CycleStatus
}