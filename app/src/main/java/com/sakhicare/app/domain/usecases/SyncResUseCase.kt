package com.sakhicare.app.domain.usecases

import com.sakhicare.app.domain.model.Result
import com.sakhicare.app.domain.repository.ResourceRepository
import javax.inject.Inject

class SyncResUseCase @Inject constructor(
    private val resourceRepository: ResourceRepository
) {
    suspend operator fun invoke(
        language: String = "en"
    ): Result<Unit> {
        return resourceRepository.syncTexts(language)
    }
}