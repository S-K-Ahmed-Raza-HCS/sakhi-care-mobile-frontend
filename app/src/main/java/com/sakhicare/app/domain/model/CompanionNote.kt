package com.sakhicare.app.domain.model

data class CompanionNote(
    val id: String,
    val userQuote: String,
    val companionResponse: String,
    val category: String,
    val cyclePhase: String? = null,
    val symptomTrigger: String? = null,
    val moodTrigger: String? = null,
    val detectedPhase: String? = null,
    val detectedSymptom: String? = null,
    val streak: Streak? = null
)

