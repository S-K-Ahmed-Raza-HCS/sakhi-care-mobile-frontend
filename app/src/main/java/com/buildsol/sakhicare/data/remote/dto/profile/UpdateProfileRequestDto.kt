package com.buildsol.sakhicare.data.remote.dto.profile
import kotlinx.serialization.Serializable

@Serializable
data class UpdateProfileRequestDto(
    val name: String? = null,
    val phoneNumber: String? = null,
    val age: Int? = null,
    val avatarUrl: String? = null
)
