package com.buildsol.sakhicare.domain.repository

interface NotificationRepository {

    suspend fun registerFcmToken(
        token: String
    )
}