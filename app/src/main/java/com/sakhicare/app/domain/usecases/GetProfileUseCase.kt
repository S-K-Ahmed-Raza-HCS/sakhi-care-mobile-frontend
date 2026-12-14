package com.sakhicare.app.domain.usecases

import com.sakhicare.app.domain.model.Result
import com.sakhicare.app.domain.model.UserProfile
import com.sakhicare.app.domain.repository.ProfileRepository
import javax.inject.Inject

class GetProfileUseCase @Inject constructor(
    private val profileRepository: ProfileRepository
) {
    suspend operator fun invoke(): Result<UserProfile>{
        return profileRepository.getProfile()
    }
}