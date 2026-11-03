package com.buildsol.sakhicare.data.remote.dto.cyclesettings

import kotlinx.serialization.Serializable

@Serializable
data class CycleSettingsDto(
    val averageCycleLengthDays: Int,
    val averagePeriodLengthDays: Int,
)
