package com.buildsol.sakhicare.data.remote.dto

data class DischargeLogDto(
    val id: String,
    val profileId: String,
    val logDate: Long,
    val colorCategory: String,
    val shade: String,
    val texture: String?,
    val odor: String?,
    val updatedAt: Long,
    val isMarkedForDeletion: Boolean = false
)
