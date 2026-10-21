package com.buildsol.sakhicare.data.remote.dto.profile

import kotlinx.serialization.Serializable

@Serializable
data class ApiErrorDto(
    val code: String? = null,
    val message: String? = null
)