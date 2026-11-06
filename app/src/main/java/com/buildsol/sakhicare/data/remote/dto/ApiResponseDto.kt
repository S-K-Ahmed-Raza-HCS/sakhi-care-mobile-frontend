package com.buildsol.sakhicare.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class ApiResponseDto<T>(
    val result: ApiResultDto<T>
)

