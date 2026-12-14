package com.sakhicare.app.domain.repository

import com.sakhicare.app.domain.model.Result

interface ResourceRepository {

    suspend fun syncTexts(
        language: String = "en"
    ): Result<Unit>

    fun getText(
        key: String,
        default: String = ""
    ): String
}