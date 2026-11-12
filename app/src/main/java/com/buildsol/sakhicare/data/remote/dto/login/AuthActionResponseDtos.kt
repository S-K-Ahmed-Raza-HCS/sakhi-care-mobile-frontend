package com.buildsol.sakhicare.data.remote.dto.login

import kotlinx.serialization.Serializable

@Serializable
data class AuthActionResponseDto(
    val result: AuthActionResultDto
)

@Serializable
data class AuthActionResultDto(
    val data: AuthActionDataDto? = null,
    val error: ApiErrorDto? = null
)

@Serializable
data class AuthActionDataDto(
    val message: String? = null,
    val verified: Boolean? = null,
    val expiresInSeconds: Int? = null,
    val cooldownSeconds: Int? = null,
    val resendCooldownSeconds: Int? = null
)