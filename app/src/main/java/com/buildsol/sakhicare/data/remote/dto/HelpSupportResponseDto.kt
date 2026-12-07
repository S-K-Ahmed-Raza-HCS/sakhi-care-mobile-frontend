package com.buildsol.sakhicare.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class HelpSupportResponseDto(
    val id: String,
    val subject: String,
    val message: String,
    val category: String,
    val status: String,
    val createdAt: String
)