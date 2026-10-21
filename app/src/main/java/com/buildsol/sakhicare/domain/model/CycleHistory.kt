package com.buildsol.sakhicare.domain.model

data class CycleHistory(
    val completedCycles: List<Cycle>,
    val freeDays: Int?,
)