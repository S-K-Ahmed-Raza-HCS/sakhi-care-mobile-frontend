package com.sakhicare.app.data.mapper

import com.sakhicare.app.data.remote.dto.login.UserDto
import com.sakhicare.app.domain.model.User

fun UserDto.toDomain(): User {
    return User(
        id = id,
        email = email,
        name = name,
        role = role,
        avatarUrl = avatarUrl
    )
}