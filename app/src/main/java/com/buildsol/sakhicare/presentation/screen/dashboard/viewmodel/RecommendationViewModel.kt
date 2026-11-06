package com.buildsol.sakhicare.presentation.screen.dashboard.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.buildsol.sakhicare.domain.model.Recommendation
import com.buildsol.sakhicare.domain.usecases.GetRecommendationsUseCase
import com.buildsol.sakhicare.presentation.screen.dashboard.CardUi
import com.buildsol.sakhicare.presentation.screen.dashboard.RecommendationIntent
import com.buildsol.sakhicare.presentation.screen.dashboard.RecommendationState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class RecommendationViewModel @Inject constructor(
    private val getRecommendations: GetRecommendationsUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(RecommendationState())
    val state: StateFlow<RecommendationState> = _state.asStateFlow()

    init {
        observeRecommendations()
    }

    fun onIntent(intent: RecommendationIntent) {
        when (intent) {
            is RecommendationIntent.AnswerMyth -> answerMyth(intent.id, intent.guess)
        }
    }

    private fun observeRecommendations() {
        viewModelScope.launch {
            val items = getRecommendations()

            if(items.data == null){
                _state.update { current ->
                    current.copy(
                        isLoading = false,
                        cards = emptyList()
                    )
                }
            }else{
                _state.update { current ->
                    val guesses = current.cards
                        .filterIsInstance<CardUi.Myth>()
                        .associate { it.id to it.guess }
                    current.copy(
                        isLoading = false,
                        cards = items.data?.map { it.toUi(guesses[it.id]) } ?: emptyList()
                    )
                }
            }
        }
    }

    private fun answerMyth(id: String, guess: Boolean) {
        _state.update { current ->
            current.copy(
                cards = current.cards.map { card ->
                    // ignore taps once answered
                    if (card is CardUi.Myth && card.id == id && card.guess == null) {
                        card.copy(guess = guess)
                    } else card
                }
            )
        }
    }
}

private fun Recommendation.toUi(guess: Boolean?): CardUi = when (this) {
    is Recommendation.Insight -> CardUi.Insight(id, body)
    is Recommendation.MythBuster -> CardUi.Myth(id, question, correctAnswer, explanation, guess)
}
