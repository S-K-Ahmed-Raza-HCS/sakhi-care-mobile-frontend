package com.buildsol.sakhicare.data.remote.dto.login

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SendOtpRequestDto(
    val email: String,
    val type: String
)

@Serializable
data class VerifyOtpRequestDto(
    val email: String,
    @SerialName("otp") val code: String,
    val type: String
)

@Serializable
data class RefreshTokenRequestDto(
    val refreshToken: String
)

@Serializable
data class PasswordResetRequestDto(
    val email: String,
    @SerialName("otp") val otpCode: String,
    val newPassword: String
)

@Serializable
data class LogoutRequestDto(
    val allDevices: Boolean = false
)

@Serializable
data class RestoreAccountRequestDto(
    val email: String,
    val password: String,
    val restoreConfirmation: Boolean
)