package com.buildsol.sakhicare.domain.model

sealed interface Recommendation {
    val id: String

    data class Insight(
        override val id: String,
        val body: String
    ) : Recommendation

    /** Yes/No trivia. [correctAnswer] true = "Yes", false = "No". */
    data class MythBuster(
        override val id: String,
        val question: String,
        val correctAnswer: Boolean,
        val explanation: String
    ) : Recommendation
}
