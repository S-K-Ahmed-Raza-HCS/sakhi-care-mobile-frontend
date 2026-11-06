package com.buildsol.sakhicare.data.mapper

import com.buildsol.sakhicare.data.remote.dto.login.AuthDataDto
import com.buildsol.sakhicare.data.remote.dto.login.RefreshTokenDataDto
import com.buildsol.sakhicare.domain.model.AuthResult
import com.buildsol.sakhicare.domain.model.AuthTokens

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



fun RefreshTokenDataDto.toDomain(): AuthTokens =
    AuthTokens(
        accessToken = accessToken,
        refreshToken = refreshToken,
        expiresIn = expiresIn,
        tokenType = tokenType,
        sessionId = sessionId
    )