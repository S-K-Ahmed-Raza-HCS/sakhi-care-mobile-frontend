package com.buildsol.sakhicare.data.remote.dto.periodlog

import com.buildsol.sakhicare.data.remote.dto.ApiErrorDto
import kotlinx.serialization.Serializable

/** `DELETE /api/v1/period-logs/{date}` response. */
@Serializable
data class PeriodLogDeleteResponse(
    val result: PeriodLogDeleteResult,
)

@Serializable
data class PeriodLogDeleteResult(
    val data: PeriodLogDeleteData? = null,
    val error: ApiErrorDto? = null,
)

@Serializable
data class PeriodLogDeleteData(
    val deleted: Boolean,
    val date: String,
)
