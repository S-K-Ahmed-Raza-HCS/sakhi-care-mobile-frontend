package com.buildsol.sakhicare.domain.usecases

import com.buildsol.sakhicare.domain.model.UpdateProfileParams
import com.buildsol.sakhicare.domain.model.UserProfile
import com.buildsol.sakhicare.domain.repository.ProfileRepository
import com.buildsol.sakhicare.domain.model.Result
import javax.inject.Inject

class UpdateProfileUseCase@Inject constructor(
    private val profileRepository: ProfileRepository
) {
    suspend operator fun invoke(params: UpdateProfileParams): Result<UserProfile> {
        return profileRepository.updateProfile(params)
    }
}
