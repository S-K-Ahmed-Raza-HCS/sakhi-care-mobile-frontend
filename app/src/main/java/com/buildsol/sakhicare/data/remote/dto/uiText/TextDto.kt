package com.buildsol.sakhicare.data.remote.dto.uiText

import kotlinx.serialization.Serializable

@Serializable
data class TextDto(
    val value: String,
    val isActive: Boolean
)