package com.buildsol.sakhicare.presentation.screen.dashboard

data class RecommendationState(
    val isLoading: Boolean = true,
    val cards: List<CardUi> = emptyList()
)

sealed interface CardUi {
    val id: String

    data class Insight(
        override val id: String,
        val body: String
    ) : CardUi

    data class Myth(
        override val id: String,
        val question: String,
        val correctAnswer: Boolean,
        val explanation: String,
        val guess: Boolean? = null
    ) : CardUi {
        val isRevealed: Boolean get() = guess != null
    }
}
sealed interface RecommendationIntent {
    data class AnswerMyth(val id: String, val guess: Boolean) : RecommendationIntent
}
