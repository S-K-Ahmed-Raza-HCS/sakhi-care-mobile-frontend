package com.buildsol.sakhicare.data.remote.dto.login
import kotlinx.serialization.Serializable

@Serializable
data class LoginRequestDto(
    val email: String,
    val password: String
)









