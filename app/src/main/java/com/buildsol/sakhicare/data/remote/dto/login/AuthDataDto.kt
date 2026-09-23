package com.buildsol.sakhicare.data.remote.dto.login

import kotlinx.serialization.Serializable

@Serializable
data class AuthDataDto(
    val token: String,
    val user: UserDto
)