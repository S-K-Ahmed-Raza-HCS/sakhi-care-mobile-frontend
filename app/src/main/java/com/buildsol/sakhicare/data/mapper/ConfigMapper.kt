package com.buildsol.sakhicare.data.mapper

import com.buildsol.sakhicare.data.remote.dto.appConfig.AppConfigResponseDto
import com.buildsol.sakhicare.domain.model.AppConfig

fun AppConfigResponseDto.toDomain(): AppConfig {
    return AppConfig(
        isUnderMaintenance = isUnderMaintenance,
        minAppVersion = minAppVersion,
        latestAppVersion = latestAppVersion,
        maintenanceMessage = maintenanceMessage
    )
}