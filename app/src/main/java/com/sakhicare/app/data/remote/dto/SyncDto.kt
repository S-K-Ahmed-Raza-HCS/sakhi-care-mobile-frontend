package com.sakhicare.app.data.remote.dto


data class SyncResponseDto(
    val success: Boolean,
    val syncedIds: List<String>,
    val failedIds: List<String> = emptyList()
)
