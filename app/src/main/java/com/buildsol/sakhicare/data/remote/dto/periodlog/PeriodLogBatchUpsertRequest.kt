package com.buildsol.sakhicare.data.remote.dto.periodlog

import kotlinx.serialization.Serializable

@Serializable
data class PeriodLogBatchUpsertRequest(
    val logs: List<PeriodLogUpsertItemDto>
)

@Serializable
data class PeriodLogUpsertItemDto(
    val date: String,
    val type: String,
    val timestamp: String? = null
)