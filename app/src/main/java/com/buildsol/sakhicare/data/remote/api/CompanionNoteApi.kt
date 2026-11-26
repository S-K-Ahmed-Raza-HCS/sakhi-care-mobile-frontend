package com.buildsol.sakhicare.data.remote.api

import com.buildsol.sakhicare.data.remote.dto.companion.CompanionNoteApiResponseDto
import com.buildsol.sakhicare.data.remote.dto.companion.CompanionNoteDto
import retrofit2.http.GET
import retrofit2.http.Query

interface CompanionNoteApi {
    @GET("api/v1/companion-notes/today")
    suspend fun getTodayCompanionNote(
        @Query("symptom") symptom: String? = null,
    ): CompanionNoteApiResponseDto<CompanionNoteDto>

    @GET("api/v1/companion-notes")
    suspend fun getCompanionNoteCatalog(
    ): CompanionNoteApiResponseDto<List<CompanionNoteDto>>
}
