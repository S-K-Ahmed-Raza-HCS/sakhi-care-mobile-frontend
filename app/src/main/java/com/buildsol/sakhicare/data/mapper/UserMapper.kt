package com.buildsol.sakhicare.data.mapper

import com.buildsol.sakhicare.data.remote.dto.login.UserDto
import com.buildsol.sakhicare.domain.model.User

fun UserDto.toDomain(): User {
    return User(
        id = id,
        email = email,
        name = name,
        role = role,
        avatarUrl = avatarUrl
    )
}