package com.buildsol.sakhicare.data.mapper

import com.buildsol.sakhicare.data.remote.dto.login.AuthActionDataDto
import com.buildsol.sakhicare.data.remote.dto.login.AuthActionResponseDto
import com.buildsol.sakhicare.data.remote.dto.login.AuthDataDto
import com.buildsol.sakhicare.data.remote.dto.login.RefreshTokenDataDto
import com.buildsol.sakhicare.domain.model.AuthResult
import com.buildsol.sakhicare.domain.model.AuthTokens
import com.buildsol.sakhicare.domain.model.OtpInfo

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
