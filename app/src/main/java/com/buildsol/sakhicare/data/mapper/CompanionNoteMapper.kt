package com.buildsol.sakhicare.data.mapper

import com.buildsol.sakhicare.data.remote.dto.companion.CompanionNoteDto
import com.buildsol.sakhicare.domain.model.CompanionNote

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
