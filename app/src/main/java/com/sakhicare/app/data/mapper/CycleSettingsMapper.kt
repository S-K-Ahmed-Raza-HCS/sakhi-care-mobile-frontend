package com.sakhicare.app.data.mapper

import com.sakhicare.app.data.remote.dto.cyclesettings.CycleSettingsDto
import com.sakhicare.app.domain.model.CycleSettings

fun CycleSettingsDto.toDomain() : CycleSettings {
    return CycleSettings(
        averageCycleLengthDays = averageCycleLengthDays,
        averagePeriodLengthDays = averagePeriodLengthDays
    )

}