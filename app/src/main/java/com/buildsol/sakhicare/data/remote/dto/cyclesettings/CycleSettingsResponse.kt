package com.buildsol.sakhicare.data.remote.dto.cyclesettings

import com.buildsol.sakhicare.data.remote.dto.ApiErrorDto
import kotlinx.serialization.Serializable

/** `GET /api/v1/cycle-settings` response. */
@Serializable
data class CycleSettingsResponse(
    val result: CycleSettingsResult,
)

@Serializable
data class CycleSettingsResult(
    val data: CycleSettingsDto? = null,
    val error: ApiErrorDto? = null,
)
