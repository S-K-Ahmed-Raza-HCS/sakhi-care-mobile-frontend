package com.buildsol.sakhicare.data.remote.dto.profile

import kotlinx.serialization.Serializable

@Serializable
data class AccountDeletionDataDto(
    val status: String,
    val message: String,
    val gracePeriodEndsAt: String,
)

