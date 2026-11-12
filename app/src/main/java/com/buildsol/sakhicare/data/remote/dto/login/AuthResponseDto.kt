package com.buildsol.sakhicare.data.remote.dto.login

import kotlinx.serialization.Serializable

@Serializable
data class AuthResponseDto(
    val result: AuthResultDto
)

@Serializable
data class AuthResultDto(
    val data: AuthDataDto? = null,
    val error: ApiErrorDto? = null
)

@Serializable
data class AuthDataDto(
    val accessToken: String,
    val refreshToken: String,
    val expiresIn: Long,
    val tokenType: String,
    val sessionId: String,
    val user: UserDto
)

@Serializable
data class ApiErrorDto(
    val code: String = "",
    val message: String = ""
)