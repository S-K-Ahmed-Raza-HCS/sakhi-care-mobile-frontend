package com.sakhicare.app.data.mapper

import com.sakhicare.app.data.remote.dto.appConfig.AppConfigResponseDto
import com.sakhicare.app.domain.model.AppConfig

fun AppConfigResponseDto.toDomain(): AppConfig {
    return AppConfig(
        isUnderMaintenance = isUnderMaintenance,
        minAppVersion = minAppVersion,
        latestAppVersion = latestAppVersion,
        maintenanceMessage = maintenanceMessage
    )
}