package com.sakhicare.app.data.mapper

import com.sakhicare.app.data.remote.dto.companion.CompanionNoteDto
import com.sakhicare.app.domain.model.CompanionNote

fun CompanionNoteDto.toDomain(): CompanionNote = CompanionNote(
    id = id,
    userQuote = userQuote,
    companionResponse = companionResponse,
    category = category,
    cyclePhase = cyclePhase,
    symptomTrigger = symptomTrigger,
    detectedPhase = detectedPhase,
    detectedSymptom = detectedSymptom,
)

fun List<CompanionNoteDto>.toDomain(): List<CompanionNote> = map(CompanionNoteDto::toDomain)
