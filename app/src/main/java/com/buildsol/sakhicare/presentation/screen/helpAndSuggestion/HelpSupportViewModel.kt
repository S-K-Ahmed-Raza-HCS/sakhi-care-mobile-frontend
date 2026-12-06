package com.buildsol.sakhicare.presentation.screen.helpAndSuggestion.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.buildsol.sakhicare.domain.model.HelpSupportCategory
import com.buildsol.sakhicare.domain.model.HelpSupportRequest
import com.buildsol.sakhicare.domain.usecases.SubmitHelpSupportUseCase
import com.buildsol.sakhicare.presentation.screen.helpAndSuggestion.HelpSupportUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HelpSupportViewModel(
    private val submitHelpSupport: SubmitHelpSupportUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(HelpSupportUiState())
    val uiState = _uiState.asStateFlow()

    fun onCategorySelected(category: HelpSupportCategory) {
        _uiState.update {
            it.copy(category = category, error = null)
        }
    }

    fun onMessageChanged(message: String) {
        if (message.length <= 500) {
            _uiState.update {
                it.copy(message = message, error = null)
            }
        }
    }

    fun submit() {
        val current = _uiState.value

        if (!current.canSubmit) {
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, error = null)
            }

            val request = HelpSupportRequest(
                category = current.category,
                message = current.message.trim()
            )

            submitHelpSupport(request)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isSubmitted = true
                        )
                    }
                }
                .onFailure { exception ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = exception.message
                                ?: "Something went wrong"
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
}