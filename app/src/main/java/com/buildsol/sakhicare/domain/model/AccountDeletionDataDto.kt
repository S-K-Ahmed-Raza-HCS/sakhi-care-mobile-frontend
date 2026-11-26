package com.buildsol.sakhicare.domain.model


data class AccountDeletion(
    val status: String,
    val message: String,
    val gracePeriodEndsAt: String,
)