package com.buildsol.sakhicare.data.remote.dto.cyclesettings

import kotlinx.serialization.Serializable

/** Body of `PATCH /api/v1/cycle-settings`. A null field leaves that setting unchanged. */
@Serializable
data class CycleSettingsPatchRequest(
    val averageCycleLengthDays: Int? = null,
    val averagePeriodLengthDays: Int? = null,
)
