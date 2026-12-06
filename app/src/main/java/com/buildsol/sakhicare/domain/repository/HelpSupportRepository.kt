package com.buildsol.sakhicare.domain.repository

import com.buildsol.sakhicare.domain.model.HelpSupportRequest
import com.buildsol.sakhicare.domain.model.HelpSupportResult

interface HelpSupportRepository {
    suspend fun submit(
        request: HelpSupportRequest
    ): Result<HelpSupportResult>
}