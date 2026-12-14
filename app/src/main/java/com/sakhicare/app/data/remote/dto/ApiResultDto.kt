package com.sakhicare.app.data.remote.dto

@kotlinx.serialization.Serializable
data class ApiResultDto<T>(
    val data: T? = null,
    val error: ApiErrorDto? = null
)