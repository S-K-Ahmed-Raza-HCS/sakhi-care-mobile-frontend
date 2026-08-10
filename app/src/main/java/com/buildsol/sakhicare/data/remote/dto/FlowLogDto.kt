package com.buildsol.sakhicare.data.remote.dto

data class FlowLogDto(
    val id: String,
    val profileId: String,
    val cycleId: String?,
    val logDate: Long,
    val padCount: Int,
    val flowIntensity: String,
    val updatedAt: Long,
    val isMarkedForDeletion: Boolean = false
)
