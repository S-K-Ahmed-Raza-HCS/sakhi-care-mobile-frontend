package com.sakhicare.app.domain.usecases

import com.sakhicare.app.domain.model.RememberMeProfile
import com.sakhicare.app.domain.repository.ProfileStorage
import javax.inject.Inject

class GetRememberMeProfileUseCase @Inject constructor(
    private val profileStorage: ProfileStorage
) {
    suspend operator fun invoke(): RememberMeProfile? {
        return profileStorage.getProfile()
    }
}
