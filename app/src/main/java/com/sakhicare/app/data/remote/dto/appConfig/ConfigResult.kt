package com.sakhicare.app.data.remote.dto.appConfig

import kotlinx.serialization.Serializable

@Serializable
data class ConfigResult(
    val data: AppConfigResponseDto?,
    val error: String?
)