package com.buildsol.sakhicare.data.remote.dto.periodlog

import com.buildsol.sakhicare.data.remote.dto.ApiErrorDto
import kotlinx.serialization.Serializable

@kotlinx.serialization.Serializable
data class PeriodLogBatchResponse(
    val result: PeriodLogBatchResult
)

@kotlinx.serialization.Serializable
data class PeriodLogBatchResult(
    val data: PeriodLogBatchData? = null,
    val error: ApiErrorDto? = null
)

@Serializable
data class PeriodLogBatchData(
    val processed: Int,
    val logs: List<PeriodLogDto> = emptyList()
)