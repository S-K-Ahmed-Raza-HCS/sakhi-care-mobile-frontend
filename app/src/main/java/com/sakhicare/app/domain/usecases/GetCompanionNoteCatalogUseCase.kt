package com.sakhicare.app.domain.usecases

import com.sakhicare.app.domain.model.CompanionNote
import com.sakhicare.app.domain.repository.CompanionNoteRepository
import javax.inject.Inject

class GetCompanionNoteCatalogUseCase @Inject constructor(
    private val repository: CompanionNoteRepository,
) {
    suspend operator fun invoke(): List<CompanionNote> = repository.getCatalog()
}
