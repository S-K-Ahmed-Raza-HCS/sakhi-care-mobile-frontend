package com.sakhicare.app.domain.usecases

import com.sakhicare.app.domain.repository.NotificationRepository
import javax.inject.Inject

class RegisterFcmTokenUseCase @Inject constructor(
    private val repository: NotificationRepository
) {

    suspend operator fun invoke(
        token: String
    ) {
        repository.registerFcmToken(token)
    }
}