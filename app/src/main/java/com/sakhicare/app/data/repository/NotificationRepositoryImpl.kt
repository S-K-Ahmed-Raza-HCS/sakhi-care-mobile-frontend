package com.sakhicare.app.data.repository

import com.sakhicare.app.domain.repository.NotificationRepository
import timber.log.Timber

class NotificationRepositoryImpl : NotificationRepository {

    override suspend fun registerFcmToken(
        token: String
    ) {

        Timber.tag("SakhiFCM").d("Register token with backend: $token")
        // here we will call SakhiCare backend
    }
}