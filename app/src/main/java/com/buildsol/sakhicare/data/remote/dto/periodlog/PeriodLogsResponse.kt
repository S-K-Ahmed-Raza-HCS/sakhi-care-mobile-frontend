package com.buildsol.sakhicare.data.remote.dto.periodlog

import com.buildsol.sakhicare.data.remote.dto.ApiErrorDto
import kotlinx.serialization.Serializable

/** `GET /api/v1/period-logs?startDate=...&endDate=...` response. */
@Serializable
data class PeriodLogsResponse(
    val result: PeriodLogsResult,
)

@Serializable
data class PeriodLogsResult(
    val data: PeriodLogsData? = null,
    val error: ApiErrorDto? = null,
)

@Serializable
data class PeriodLogsData(
    val logs: List<PeriodLogDto> = emptyList(),
)
