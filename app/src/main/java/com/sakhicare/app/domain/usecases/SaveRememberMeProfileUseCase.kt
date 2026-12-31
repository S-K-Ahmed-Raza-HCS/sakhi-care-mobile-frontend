package com.sakhicare.app.domain.usecases

import com.sakhicare.app.domain.model.RememberMeProfile
import com.sakhicare.app.domain.repository.ProfileStorage
import javax.inject.Inject

class SaveRememberMeProfileUseCase @Inject constructor(
    private val profileStorage: ProfileStorage
) {
    suspend operator fun invoke(email: String, password: String, isRememberMe: Boolean) {
        if (isRememberMe) {
            profileStorage.saveProfile(
                RememberMeProfile(
                    email = email.trim(),
                    password = password
                )
            )
        } else {
            profileStorage.clearProfile()
        }
    }
}
