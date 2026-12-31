package com.sakhicare.app.data.mapper

import com.sakhicare.app.data.remote.dto.companion.CompanionNoteDto
import com.sakhicare.app.data.remote.dto.companion.StreakDto
import com.sakhicare.app.domain.model.CompanionNote
import com.sakhicare.app.domain.model.Streak

fun CompanionNoteDto.toDomain(): CompanionNote = CompanionNote(
    id = id,
    userQuote = userQuote,
    companionResponse = companionResponse,
    category = category,
    cyclePhase = cyclePhase,
    symptomTrigger = symptomTrigger,
    moodTrigger = moodTrigger,
    detectedPhase = detectedPhase,
    detectedSymptom = detectedSymptom,
    streak = streak?.toDomain()
)

fun StreakDto.toDomain(): Streak = Streak(
    currentStreak = currentStreak,
    longestStreak = longestStreak,
    completedCycles = completedCycles,
    maxStreak = maxStreak,
    lastStreakAt = lastStreakAt,
    lastStreakDate = lastStreakDate,
    incremented = incremented,
    wasReset = wasReset,
    cycleCompleted = cycleCompleted
)

fun List<CompanionNoteDto>.toDomain(): List<CompanionNote> =
    map(CompanionNoteDto::toDomain)