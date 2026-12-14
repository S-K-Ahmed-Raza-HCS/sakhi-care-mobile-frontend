package com.sakhicare.app.domain.repository

import com.sakhicare.app.domain.model.HelpSupportRequest
import com.sakhicare.app.domain.model.HelpSupportResult
import com.sakhicare.app.domain.model.SuggestionRequest
import com.sakhicare.app.domain.model.SuggestionResult

interface HelpSupportRepository {

    suspend fun submitHelpRequest(
        request: HelpSupportRequest
    ): Result<HelpSupportResult>

    suspend fun submitSuggestion(
        request: SuggestionRequest
    ): Result<SuggestionResult>
}