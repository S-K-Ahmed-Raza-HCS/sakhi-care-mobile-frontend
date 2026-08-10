package com.buildsol.sakhicare.data.remote.dto

data class EntitlementDto(
    val isPremium: Boolean,
    val expiresAt: Long?               // null = one-time unlock, non-null = subscription expiry
)
