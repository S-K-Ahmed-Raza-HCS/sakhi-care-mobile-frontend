package com.sakhicare.app.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class SubmitSuggestionRequestDto(
    val suggestion: String
)