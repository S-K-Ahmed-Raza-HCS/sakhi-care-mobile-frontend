package com.buildsol.sakhicare.data.remote.dto.appConfig

import kotlinx.serialization.Serializable

@Serializable
data class AppConfigResponse(
    val result: ConfigResult
)

