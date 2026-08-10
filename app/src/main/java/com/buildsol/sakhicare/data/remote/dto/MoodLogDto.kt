package com.buildsol.sakhicare.data.remote.dto

data class MoodLogDto(
    val id: String,
    val profileId: String,
    val cycleId: String?,
    val logDate: Long,
    val stressLevel: Int,
    val moodLabel: String,
    val updatedAt: Long,
    val isMarkedForDeletion: Boolean = false
)
