package com.sakhicare.app.domain.usecases

import com.sakhicare.app.domain.model.CompanionNote
import com.sakhicare.app.domain.repository.CompanionNoteRepository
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
