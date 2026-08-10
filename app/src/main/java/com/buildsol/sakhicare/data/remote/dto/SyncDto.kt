package com.buildsol.sakhicare.data.remote.dto

/** Generic response for any push call. */
data class SyncResponseDto(
    val success: Boolean,
    val syncedIds: List<String>,
    val failedIds: List<String> = emptyList()
)
