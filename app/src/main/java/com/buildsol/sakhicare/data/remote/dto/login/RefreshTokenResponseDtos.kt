package com.buildsol.sakhicare.data.remote.dto.login

import kotlinx.serialization.Serializable

@Serializable
data class RefreshTokenResponseDto(
    val result: RefreshTokenResultDto
)

@Serializable
data class RefreshTokenResultDto(
    val data: RefreshTokenDataDto? = null,
    val error: ApiErrorDto? = null
)

@Serializable
data class RefreshTokenDataDto(
    val accessToken: String,
    val refreshToken: String? = null,
    val expiresIn: Long,
    val tokenType: String,
    val sessionId: String
)