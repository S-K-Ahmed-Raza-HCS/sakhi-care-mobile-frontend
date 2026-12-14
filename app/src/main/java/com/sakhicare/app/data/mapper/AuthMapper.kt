package com.sakhicare.app.data.mapper

import com.sakhicare.app.data.remote.dto.login.AuthActionDataDto
import com.sakhicare.app.data.remote.dto.login.AuthDataDto
import com.sakhicare.app.data.remote.dto.login.RefreshTokenDataDto
import com.sakhicare.app.domain.model.AuthResult
import com.sakhicare.app.domain.model.AuthTokens
import com.sakhicare.app.domain.model.OtpInfo

fun AuthDataDto.toDomain(): AuthResult {
    return AuthResult(
        accessToken = accessToken,
        refreshToken = refreshToken,
        expiresIn = expiresIn,
        tokenType = tokenType,
        sessionId = sessionId,
        user = user.toDomain()
    )
}



fun RefreshTokenDataDto.toDomain(fallbackRefreshToken: String = ""): AuthTokens =
    AuthTokens(
        accessToken = accessToken,
        refreshToken = refreshToken ?: fallbackRefreshToken,
        expiresIn = expiresIn,
        tokenType = tokenType,
        sessionId = sessionId
    )

fun AuthActionDataDto.toDomain() = OtpInfo(
    expiresInSeconds = expiresInSeconds ?: -1,
    cooldownSeconds = cooldownSeconds ?: resendCooldownSeconds ?: -1
)
