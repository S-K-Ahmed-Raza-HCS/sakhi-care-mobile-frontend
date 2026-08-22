package com.buildsol.sakhicare.data.remote.dto


data class SyncResponseDto(
    val success: Boolean,
    val syncedIds: List<String>,
    val failedIds: List<String> = emptyList()
)
