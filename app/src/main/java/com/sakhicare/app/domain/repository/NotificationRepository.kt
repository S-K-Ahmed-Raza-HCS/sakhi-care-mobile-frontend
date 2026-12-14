package com.sakhicare.app.domain.repository

interface NotificationRepository {

    suspend fun registerFcmToken(
        token: String
    )
}