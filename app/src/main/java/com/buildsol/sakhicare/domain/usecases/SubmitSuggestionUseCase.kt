package com.buildsol.sakhicare.domain.usecases

import com.buildsol.sakhicare.domain.model.SuggestionRequest
import com.buildsol.sakhicare.domain.model.SuggestionResult
import com.buildsol.sakhicare.domain.repository.HelpSupportRepository
import javax.inject.Inject

class SubmitSuggestionUseCase @Inject constructor(
    private val repository: HelpSupportRepository,
    private val validateSuggestion: ValidateSuggestionUseCase
) {

    suspend operator fun invoke(
        request: SuggestionRequest
    ): Result<SuggestionResult> {

        if (!validateSuggestion(request.suggestion)) {
            return Result.failure(
                IllegalArgumentException(
                    "Please enter a suggestion."
                )
            )
        }

        return repository.submitSuggestion(request)
    }
}


class ValidateSuggestionUseCase @Inject constructor() {

    operator fun invoke(suggestion: String): Boolean {
        return suggestion.isNotBlank()
    }
}