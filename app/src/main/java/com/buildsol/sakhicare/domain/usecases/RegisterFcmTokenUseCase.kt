package com.buildsol.sakhicare.domain.usecases

import com.buildsol.sakhicare.domain.repository.NotificationRepository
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