package com.buildsol.sakhicare.data.mapper

import com.buildsol.sakhicare.data.remote.dto.profile.AccountDeletionDataDto
import com.buildsol.sakhicare.data.remote.dto.profile.UpdateProfileRequestDto
import com.buildsol.sakhicare.data.remote.dto.profile.UserProfileDto
import com.buildsol.sakhicare.domain.model.AccountDeletion
import com.buildsol.sakhicare.domain.model.UpdateProfileParams
import com.buildsol.sakhicare.domain.model.UserProfile


fun UserProfileDto.toDomain(): UserProfile {
    return UserProfile(
        id = id,
        email = email,
        name = name,
        age = age,
        phoneNumber = phoneNumber,
        avatarUrl = avatarUrl
    )
}

fun UpdateProfileParams.toDto(): UpdateProfileRequestDto {
    return UpdateProfileRequestDto(
        name = name,
        age = age,
        phoneNumber = phoneNumber,
        avatarUrl = avatarUrl
    )
}

fun UpdateProfileRequestDto.toDomain(): UpdateProfileParams {
    return UpdateProfileParams(
        name = name,
        age = age,
        phoneNumber = phoneNumber,
        avatarUrl = avatarUrl
    )
}

fun AccountDeletionDataDto.toDomain(): AccountDeletion {
    return AccountDeletion(
        status = status,
        message = message,
        gracePeriodEndsAt = gracePeriodEndsAt
    )
}
