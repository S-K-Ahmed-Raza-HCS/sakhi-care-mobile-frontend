package com.buildsol.sakhicare.data.remote.dto

data class CycleDto(
    val id: String,
    val profileId: String,
    val startDate: Long,
    val endDate: Long?,
    val avgCycleLength: Int,
    val avgPeriodLength: Int,
    val updatedAt: Long,
    val isMarkedForDeletion: Boolean = false
)
