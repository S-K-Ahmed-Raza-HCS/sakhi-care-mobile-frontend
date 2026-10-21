package com.buildsol.sakhicare.data.remote.dto.profile

import kotlinx.serialization.Serializable

@Serializable
data class ProfileResult(
    val data: UserProfileDto? = null,
    val error: ApiErrorDto? = null
)