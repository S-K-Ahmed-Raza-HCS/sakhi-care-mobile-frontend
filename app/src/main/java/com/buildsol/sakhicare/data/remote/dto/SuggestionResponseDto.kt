package com.buildsol.sakhicare.data.remote.dto

import kotlinx.serialization.Serializable


@Serializable
data class SuggestionResponseDto(
    val id: String,
    val suggestion: String,
    val status: String,
    val createdAt: String
)