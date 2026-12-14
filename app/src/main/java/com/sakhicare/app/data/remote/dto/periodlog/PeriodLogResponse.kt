package com.sakhicare.app.data.remote.dto.periodlog

import com.sakhicare.app.data.remote.dto.ApiErrorDto
import kotlinx.serialization.Serializable

/** `PUT /api/v1/period-logs/{date}` and `GET /api/v1/period-logs/{date}` responses. */
@Serializable
data class PeriodLogResponse(
    val result: PeriodLogResult,
)

@Serializable
data class PeriodLogResult(
    val data: PeriodLogDto? = null,
    val error: ApiErrorDto? = null,
)
