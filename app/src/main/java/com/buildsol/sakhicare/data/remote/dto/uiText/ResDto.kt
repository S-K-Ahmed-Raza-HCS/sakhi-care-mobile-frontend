package com.buildsol.sakhicare.data.remote.dto.uiText

import kotlinx.serialization.Serializable

@Serializable
data class ResDto(
    val value: String,
    val isActive: Boolean,
    val isImageUrl: Boolean,
)