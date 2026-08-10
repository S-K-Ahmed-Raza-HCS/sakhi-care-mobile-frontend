package com.buildsol.sakhicare.data.remote.dto

data class RegisterRequestDto(
    val email: String,
    val password: String,
    val relationship: String          // SELF, MOM, SISTER, DAUGHTER, OTHER
)

data class LoginRequestDto(
    val email: String,
    val password: String
)

data class RefreshRequestDto(
    val refreshToken: String
)

data class AuthResponseDto(
    val userId: String,
    val accessToken: String,
    val refreshToken: String,
    val expiresIn: Long                // seconds
)
