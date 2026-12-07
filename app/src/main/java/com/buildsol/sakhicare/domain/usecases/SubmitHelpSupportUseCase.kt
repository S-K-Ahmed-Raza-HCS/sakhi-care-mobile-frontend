package com.buildsol.sakhicare.domain.usecases

import com.buildsol.sakhicare.domain.model.HelpSupportRequest
import com.buildsol.sakhicare.domain.model.HelpSupportResult
import com.buildsol.sakhicare.domain.repository.HelpSupportRepository
import javax.inject.Inject

class SubmitHelpSupportUseCase @Inject constructor(
    private val repository: HelpSupportRepository,
    private val validateMessage: ValidateHelpSupportMessageUseCase
) {

    suspend operator fun invoke(
        request: HelpSupportRequest
    ): Result<HelpSupportResult> {

        if (request.subject.isBlank()) {
            return Result.failure(
                IllegalArgumentException("Please enter a subject.")
            )
        }

        if (!validateMessage(request.message)) {
            return Result.failure(
                IllegalArgumentException(
                    "Please enter a message between 1 and 500 characters."
                )
            )
        }

        return repository.submitHelpRequest(request)
    }
}