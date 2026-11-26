package com.buildsol.sakhicare.data.remote.dto.companion

import kotlinx.serialization.Serializable

@Serializable
data class CompanionNoteDto(
    val id: String,
    val userQuote: String,
    val companionResponse: String,
    val category: String,
    val cyclePhase: String? = null,
    val symptomTrigger: String? = null,
    val detectedPhase: String? = null,
    val detectedSymptom: String? = null,
)

/** API envelope used by the companion-notes endpoints: { "result": { "data": ..., "error": ... } }. */
@Serializable
data class CompanionNoteApiResponseDto<T>(
    val result: CompanionNoteResultDto<T>,
)

@Serializable
data class CompanionNoteResultDto<T>(
    val data: T? = null,
    val error: CompanionNoteErrorDto? = null,
)

@Serializable
data class CompanionNoteErrorDto(
    val message: String? = null,
    val code: String? = null,
)
