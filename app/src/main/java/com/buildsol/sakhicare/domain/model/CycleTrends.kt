package com.buildsol.sakhicare.domain.model

sealed interface CycleTrends {
    data class Locked(val logged: Int, val required: Int) : CycleTrends

    data class Unlocked(
        val cycles: List<Cycle>,
        val averageLengthDays: Int,
        val freeDays: Int?,
    ) : CycleTrends
}
