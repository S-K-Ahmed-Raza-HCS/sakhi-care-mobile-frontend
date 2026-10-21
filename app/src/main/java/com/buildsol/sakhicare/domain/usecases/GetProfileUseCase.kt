package com.buildsol.sakhicare.domain.usecases

import com.buildsol.sakhicare.domain.model.Result
import com.buildsol.sakhicare.domain.model.UserProfile
import com.buildsol.sakhicare.domain.repository.ProfileRepository
import javax.inject.Inject

class GetProfileUseCase @Inject constructor(
    private val profileRepository: ProfileRepository
) {
    suspend operator fun invoke(): Result<UserProfile>{
        return profileRepository.getProfile()
    }
}