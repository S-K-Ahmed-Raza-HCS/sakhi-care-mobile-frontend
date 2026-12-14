package com.sakhicare.app.domain.usecases

import com.sakhicare.app.domain.model.UpdateProfileParams
import com.sakhicare.app.domain.model.UserProfile
import com.sakhicare.app.domain.repository.ProfileRepository
import com.sakhicare.app.domain.model.Result
import javax.inject.Inject

class UpdateProfileUseCase@Inject constructor(
    private val profileRepository: ProfileRepository
) {
    suspend operator fun invoke(params: UpdateProfileParams): Result<UserProfile> {
        return profileRepository.updateProfile(params)
    }
}
