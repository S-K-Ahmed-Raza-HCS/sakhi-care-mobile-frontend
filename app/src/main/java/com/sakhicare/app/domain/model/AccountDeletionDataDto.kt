package com.sakhicare.app.domain.model


data class AccountDeletion(
    val status: String,
    val message: String,
    val gracePeriodEndsAt: String,
)