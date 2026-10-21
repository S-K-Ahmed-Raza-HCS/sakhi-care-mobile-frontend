package com.buildsol.sakhicare.data.mapper

import com.buildsol.sakhicare.data.remote.dto.profile.UserProfileDto
import com.buildsol.sakhicare.domain.model.UserProfile


fun UserProfileDto.toDomain(): UserProfile {
    return UserProfile(
        id = id,
        email = email,
        name = name,
        avatarUrl = avatarUrl,
    )
}