package com.buildsol.sakhicare.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class ApiResponse<T>(
    val result: ApiResultDto<T>
)

