package com.buildsol.sakhicare.domain.repository

import com.buildsol.sakhicare.domain.model.Result

interface ResourceRepository {

    suspend fun syncTexts(
        language: String = "en"
    ): Result<Unit>

    fun getText(
        key: String,
        default: String = ""
    ): String

    fun getImages(
        key: String,
        default: String = ""
    ):String
}