package com.buildsol.sakhicare.domain.repository

import com.buildsol.sakhicare.domain.model.HelpSupportRequest
import com.buildsol.sakhicare.domain.model.HelpSupportResult
import com.buildsol.sakhicare.domain.model.SuggestionRequest
import com.buildsol.sakhicare.domain.model.SuggestionResult

interface HelpSupportRepository {

    suspend fun submitHelpRequest(
        request: HelpSupportRequest
    ): Result<HelpSupportResult>

    suspend fun submitSuggestion(
        request: SuggestionRequest
    ): Result<SuggestionResult>
}