package com.buildsol.sakhicare.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class SubmitSuggestionRequestDto(
    val suggestion: String
)