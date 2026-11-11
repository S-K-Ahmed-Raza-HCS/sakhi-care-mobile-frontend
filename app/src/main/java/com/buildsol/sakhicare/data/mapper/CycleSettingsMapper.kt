package com.buildsol.sakhicare.data.mapper

import com.buildsol.sakhicare.data.remote.dto.cyclesettings.CycleSettingsDto
import com.buildsol.sakhicare.domain.model.CycleSettings

fun CycleSettingsDto.toDomain() : CycleSettings {
    return CycleSettings(
        averageCycleLengthDays = averageCycleLengthDays,
        averagePeriodLengthDays = averagePeriodLengthDays
    )

}