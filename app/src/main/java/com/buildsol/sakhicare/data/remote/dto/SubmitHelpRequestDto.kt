package com.buildsol.sakhicare.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class SubmitHelpRequestDto(
    val subject: String,
    val message: String,
    val category: String? = null
)