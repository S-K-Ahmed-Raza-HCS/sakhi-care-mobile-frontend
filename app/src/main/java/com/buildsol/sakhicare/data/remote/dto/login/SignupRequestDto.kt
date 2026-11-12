package com.buildsol.sakhicare.data.remote.dto.login

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SignupRequestDto(
    val email: String,
    val password: String,
    val name: String,
    val phoneNumber: String? = null,
    val age: Int? = null,
    @SerialName("otp") val otpCode: String
)