package com.sakhicare.app.domain.repository

import com.sakhicare.app.domain.model.CompanionNote

interface CompanionNoteRepository {
    suspend fun getTodayNote(symptom: String? = null): CompanionNote
    suspend fun getCatalog(): List<CompanionNote>
}
