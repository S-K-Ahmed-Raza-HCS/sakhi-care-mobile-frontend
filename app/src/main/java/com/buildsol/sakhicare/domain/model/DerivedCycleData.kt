package com.buildsol.sakhicare.domain.model

import java.time.LocalDate

/** Everything the dashboard needs, derived from DayLogs + settings. Never stored. */
data class DerivedCycleData(
    /** Start date of every logged period, oldest first. */
    val periodStarts: List<LocalDate>,
    /** Completed cycles built from logged starts only, with implausible lengths removed. */
    val completedCycles: List<Cycle>,
    /** Latest logged period start + effective cycle/period length. Null = nothing logged. */
    val currentCycle: CurrentCycle?,
    /** Days of the current period the user has not answered yet (shown, but not history). */
    val estimatedPeriodDays: Set<LocalDate>,
) {
    companion object {
        val EMPTY = DerivedCycleData(emptyList(), emptyList(), null, emptySet())
    }
}
