package com.buildsol.sakhicare.domain.usecases

import com.buildsol.sakhicare.domain.model.Result
import com.buildsol.sakhicare.domain.repository.ProfileRepository
import javax.inject.Inject

class DeleteAccountUseCase @Inject constructor(
    private val profileRepository: ProfileRepository
) {
    suspend operator fun invoke(): Result<Unit> {
        return profileRepository.deleteAccount().fold(
            onSuccess = { Result.success(Unit) },
            onFailure = { exception -> Result.failure(exception) }
        )
    }
}
