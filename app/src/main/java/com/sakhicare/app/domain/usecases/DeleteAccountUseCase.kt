package com.sakhicare.app.domain.usecases

import com.sakhicare.app.domain.model.Result
import com.sakhicare.app.domain.repository.ProfileRepository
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
