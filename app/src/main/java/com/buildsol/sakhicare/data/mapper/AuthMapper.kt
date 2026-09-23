package com.buildsol.sakhicare.data.mapper

import com.buildsol.sakhicare.data.remote.dto.login.AuthDataDto
import com.buildsol.sakhicare.domain.model.AuthResult

fun AuthDataDto.toDomain(): AuthResult {
    return AuthResult(
        token = token,
        user = user.toDomain()
    )
}