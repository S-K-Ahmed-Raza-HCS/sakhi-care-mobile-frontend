package com.buildsol.sakhicare.domain.usecases

import com.buildsol.sakhicare.domain.model.CompanionNote
import com.buildsol.sakhicare.domain.repository.CompanionNoteRepository
import timber.log.Timber
import javax.inject.Inject

class GetTodayCompanionNoteUseCase @Inject constructor(
    private val repository: CompanionNoteRepository,
) {
    suspend operator fun invoke(symptom: String? = null): CompanionNote {
        Timber.tag("CompanionNote").e("get today companion note - symptom: $symptom")
        val note = repository.getTodayNote(symptom)
        Timber.tag("CompanionNote").e("get today companion note - result: $note")
        return note
    }
}
