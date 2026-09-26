package com.buildsol.sakhicare.domain.usecases

import com.buildsol.sakhicare.domain.repository.NotificationRepository

class RegisterFcmTokenUseCase(
    private val repository: NotificationRepository
) {

    suspend operator fun invoke(
        token: String
    ) {
        repository.registerFcmToken(token)
    }
}