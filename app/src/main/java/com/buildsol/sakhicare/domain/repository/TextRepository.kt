package com.buildsol.sakhicare.domain.repository

import com.buildsol.sakhicare.domain.model.Result

interface TextRepository {

    suspend fun syncTexts(
        language: String = "en"
    ): Result<Unit>

    fun getText(
        key: String,
        default: String = ""
    ): String
}