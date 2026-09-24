package com.buildsol.sakhicare.data.remote.dto.appConfig

import kotlinx.serialization.Serializable

@Serializable
data class AppConfigResponseDto(
    val isUnderMaintenance: Boolean,
    val minAppVersion: String,
    val latestAppVersion: String,
    val maintenanceMessage: String? = null
)