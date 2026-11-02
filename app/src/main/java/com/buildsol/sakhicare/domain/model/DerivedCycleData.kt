package com.buildsol.sakhicare.domain.model

/** Everything the dashboard needs, derived from DayLogs + settings. Never stored. */
data class DerivedCycleData(
    /** Start date of every logged period, oldest first. */
    val periodStarts: List<Long>,
    /** Completed cycles built from logged starts only, with implausible lengths removed. */
    val completedCycles: List<Cycle>,
    /** Latest logged period start + effective cycle/period length. Null = nothing logged. */
    val currentCycle: CurrentCycle?,
    /** Days of the current period the user has not answered yet (shown, but not history). */
    val estimatedPeriodDays: Set<Long>,
) {
    companion object {
        val EMPTY = DerivedCycleData(emptyList(), emptyList(), null, emptySet())
    }
}
