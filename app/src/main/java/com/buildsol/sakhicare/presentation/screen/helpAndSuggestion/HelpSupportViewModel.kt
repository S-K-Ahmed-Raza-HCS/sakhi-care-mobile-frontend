package com.buildsol.sakhicare.presentation.screen.helpAndSuggestion

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.buildsol.sakhicare.domain.model.HelpSupportCategory
import com.buildsol.sakhicare.domain.model.HelpSupportRequest
import com.buildsol.sakhicare.domain.model.SuggestionRequest
import com.buildsol.sakhicare.domain.usecases.SubmitHelpSupportUseCase
import com.buildsol.sakhicare.domain.usecases.SubmitSuggestionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HelpSupportViewModel @Inject constructor(
    private val submitHelpSupport: SubmitHelpSupportUseCase,
    private val submitSuggestion: SubmitSuggestionUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(HelpSupportUiState())
    val uiState = _uiState.asStateFlow()

    fun onCategorySelected(category: HelpSupportCategory) {
        _uiState.update {
            it.copy(category = category, error = null)
        }
    }

    fun onMessageChanged(message: String) {
        if (message.length <= MESSAGE_MAX_LENGTH) {
            _uiState.update {
                it.copy(message = message, error = null)
            }
        }
    }

    fun submit() {
        val current = _uiState.value

        if (!current.canSubmit) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, error = null)
            }

            val message = current.message.trim()

            val result = when (current.category) {
                HelpSupportCategory.SUGGESTION -> {
                    submitSuggestion(
                        SuggestionRequest(suggestion = message)
                    ).map { Unit }
                }

                HelpSupportCategory.NEED_HELP -> {
                    submitHelpSupport(
                        HelpSupportRequest(
                            subject = "Need Help",
                            message = message,
                            category = null
                        )
                    ).map { Unit }
                }

                HelpSupportCategory.REPORT -> {
                    submitHelpSupport(
                        HelpSupportRequest(
                            subject = "Bug Report",
                            message = message,
                            category = "bug"
                        )
                    ).map { Unit }
                }
            }

            result
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isSubmitted = true,
                            error = null
                        )
                    }
                }
                .onFailure { exception ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = exception.message
                                ?: "Something went wrong. Please try again."
                        )
                    }
                }
        }
    }

    fun resetSubmission() {
        _uiState.update {
            HelpSupportUiState()
        }
    }

    private companion object {
        const val MESSAGE_MAX_LENGTH = 500
    }
}
