package com.sakhicare.app.data.repository

import com.sakhicare.app.data.mapper.toDomain
import com.sakhicare.app.data.remote.api.CompanionNoteApi
import com.sakhicare.app.domain.model.CompanionNote
import com.sakhicare.app.domain.repository.CompanionNoteRepository
import timber.log.Timber
import javax.inject.Inject

class CompanionNoteRepositoryImpl @Inject constructor(
    private val api: CompanionNoteApi,
) : CompanionNoteRepository {

    override suspend fun getTodayNote(symptom: String?): CompanionNote {
        val response = api.getTodayCompanionNote(
            symptom = symptom,
        )
        Timber.tag("CompanionNote impl").e("get today companion note - response: $response, error: ${response.result.error}, data: ${response.result.data}")
        return response.result.data?.toDomain()
            ?: throw CompanionNoteApiException(
                response.result.error?.message ?: "Today's companion note was empty."
            )
    }

    override suspend fun getCatalog(): List<CompanionNote> {
        val response = api.getCompanionNoteCatalog()
        Timber.tag("CompanionNote impl").e("get companion note catalog - response: $response, error: ${response.result.error}, data count: ${response.result.data?.size}")
        return response.result.data?.toDomain()
            ?: throw CompanionNoteApiException(
                response.result.error?.message ?: "Companion note catalog was empty."
            )
    }
}

class CompanionNoteApiException(message: String) : Exception(message)
