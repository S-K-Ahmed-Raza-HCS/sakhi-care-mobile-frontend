package com.sakhicare.app.data.remote.dto.login
import kotlinx.serialization.Serializable

@Serializable
data class LoginRequestDto(
    val email: String,
    val password: String
)









