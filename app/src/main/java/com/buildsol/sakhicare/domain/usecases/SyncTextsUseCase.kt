package com.buildsol.sakhicare.domain.usecases

import com.buildsol.sakhicare.domain.model.Result
import com.buildsol.sakhicare.domain.repository.TextRepository
import javax.inject.Inject

class SyncTextsUseCase @Inject constructor(
    private val textRepository: TextRepository
) {
    suspend operator fun invoke(
        language: String = "en"
    ): Result<Unit> {
        return textRepository.syncTexts(language)
    }
}