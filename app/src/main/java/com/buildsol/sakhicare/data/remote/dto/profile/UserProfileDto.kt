package com.buildsol.sakhicare.data.remote.dto.profile

import kotlinx.serialization.Serializable

@Serializable
data class UserProfileDto(
    val id: String,
    val email: String,
    val name: String,
    val avatarUrl: String? = null
)