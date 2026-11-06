package com.buildsol.sakhicare.domain.model


/** Returned by login, signup, google and restore-account. `User` is your existing model. */


data class SignupParams(
    val email: String,
    val password: String,
    val name: String,
    val age: Int,
    val otpCode: String,
    val phoneNumber: String? = null
)


data class OtpInfo(
    val expiresInSeconds: Int,
    val cooldownSeconds: Int
)

data class AuthTokens(
    val accessToken: String,
    val refreshToken: String,
    val expiresIn: Long,
    val tokenType: String,
    val sessionId: String
)

data class AuthResult(
    val accessToken: String,
    val refreshToken: String,
    val expiresIn: Long,
    val tokenType: String,
    val sessionId: String,
    val user: User
)

enum class OtpType {
    SIGNUP_VERIFICATION,
    PASSWORD_RESET
}