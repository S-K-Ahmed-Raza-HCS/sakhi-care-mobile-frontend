package com.buildsol.sakhicare.presentation.screen.symptomlog

import androidx.lifecycle.viewModelScope
import com.buildsol.sakhicare.core.presentation.app.AppViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SymptomLogViewModel @Inject constructor() : AppViewModel() {
    private val _uiState = MutableStateFlow(SymptomLogUiState())
    val uiState: StateFlow<SymptomLogUiState> = _uiState.asStateFlow()

    fun onPageChanged(page: Int) {
        _uiState.update { it.copy(currentPage = page) }
    }

    fun onBackClick() {
        _uiState.update { it.copy(currentPage = (it.currentPage - 1).coerceAtLeast(0)) }
    }

    fun onTimingSelected(option: TimingOption) {
        _uiState.update { it.copy(dizzinessTiming = option) }
    }

    fun onDizzinessFeelingToggled(option: DizzinessFeelingOption) {
        _uiState.update { current ->
            val updated = if (current.crampFeelings.contains(option)) {
                current.crampFeelings - option
            } else {
                current.crampFeelings + option
            }
            current.copy(crampFeelings = updated)
        }
    }

    fun onCustomFeelingAdded(text: String) {
        _uiState.update { it.copy(customCrampFeeling = text) }
    }

    fun onFrequencySelected(option: FrequencyOption) {
        _uiState.update { it.copy(frequency = option) }
    }

    fun onDurationSelected(option: DurationOption) {
        _uiState.update { it.copy(duration = option) }
    }

    fun onImpactToggled(option: ImpactOption) {
        _uiState.update { current ->
            val updated = if (current.functionalImpacts.contains(option)) {
                current.functionalImpacts - option
            } else {
                current.functionalImpacts + option
            }
            current.copy(functionalImpacts = updated)
        }
    }

    fun onContextToggled(option: ContextOption) {
        _uiState.update { current ->
            val updated = if (current.surroundingContext.contains(option)) {
                current.surroundingContext - option
            } else {
                current.surroundingContext + option
            }
            current.copy(surroundingContext = updated)
        }
    }

    fun onContinueClicked() {
        val state = _uiState.value
        if (state.isLastPage) {
            submit()
        } else {
            _uiState.update { it.copy(currentPage = (it.currentPage + 1).coerceAtMost(SymptomLogUiState.PAGE_COUNT - 1)) }
        }
    }

    private fun submit() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                _uiState.update { it.copy(isLoading = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message ?: "Save failed") }
            }
        }
    }
}
