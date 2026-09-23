package com.buildsol.sakhicare.data.remote.dto.login

import kotlinx.serialization.Serializable

@Serializable
data class AuthResponseDto(
    val result: AuthResultDto
)