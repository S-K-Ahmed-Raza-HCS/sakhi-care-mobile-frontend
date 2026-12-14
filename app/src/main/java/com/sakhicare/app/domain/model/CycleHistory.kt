package com.sakhicare.app.domain.model

data class CycleHistory(
    val completedCycles: List<Cycle>,
    val freeDays: Int?,
)