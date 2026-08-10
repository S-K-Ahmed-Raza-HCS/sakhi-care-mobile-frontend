package com.buildsol.sakhicare.data.remote.dto

data class PainLogDto(
    val id: String,
    val profileId: String,
    val logDate: Long,
    val zone: String,
    val intensityLevel: Int,
    val updatedAt: Long,
    val isMarkedForDeletion: Boolean = false
)
