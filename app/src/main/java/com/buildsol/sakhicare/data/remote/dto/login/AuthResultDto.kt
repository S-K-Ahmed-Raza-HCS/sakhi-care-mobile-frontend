package com.buildsol.sakhicare.data.remote.dto.login

import kotlinx.serialization.Serializable

@Serializable
data class AuthResultDto(
    val data: AuthDataDto? = null,
    val error: ApiErrorDto? = null
)