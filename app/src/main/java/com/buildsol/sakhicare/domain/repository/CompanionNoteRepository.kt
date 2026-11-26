package com.buildsol.sakhicare.domain.repository

import com.buildsol.sakhicare.domain.model.CompanionNote

interface CompanionNoteRepository {
    suspend fun getTodayNote(symptom: String? = null): CompanionNote
    suspend fun getCatalog(): List<CompanionNote>
}
