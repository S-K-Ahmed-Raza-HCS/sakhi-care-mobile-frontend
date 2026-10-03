package com.buildsol.sakhicare.domain.usecases

import com.buildsol.sakhicare.domain.model.Result
import com.buildsol.sakhicare.domain.repository.ResourceRepository
import javax.inject.Inject

class SyncTextsUseCase @Inject constructor(
    private val resourceRepository: ResourceRepository
) {
    suspend operator fun invoke(
        language: String = "en"
    ): Result<Unit> {
        return resourceRepository.syncTexts(language)
    }
}