package com.buildsol.sakhicare.domain.usecases

import com.buildsol.sakhicare.domain.model.CompanionNote
import com.buildsol.sakhicare.domain.repository.CompanionNoteRepository
import javax.inject.Inject

class GetCompanionNoteCatalogUseCase @Inject constructor(
    private val repository: CompanionNoteRepository,
) {
    suspend operator fun invoke(): List<CompanionNote> = repository.getCatalog()
}
