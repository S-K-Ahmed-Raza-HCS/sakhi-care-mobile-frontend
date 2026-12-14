package com.sakhicare.app.data.mapper

import com.sakhicare.app.data.remote.dto.profile.AccountDeletionDataDto
import com.sakhicare.app.data.remote.dto.profile.UpdateProfileRequestDto
import com.sakhicare.app.data.remote.dto.profile.UserProfileDto
import com.sakhicare.app.domain.model.AccountDeletion
import com.sakhicare.app.domain.model.UpdateProfileParams
import com.sakhicare.app.domain.model.UserProfile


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
