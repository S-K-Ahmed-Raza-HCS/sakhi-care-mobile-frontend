@file:Suppress("MemberVisibilityCanBePrivate")

package com.buildsol.sakhicare.presentation.screen.cramplog

import androidx.lifecycle.viewModelScope
import com.buildsol.sakhicare.core.presentation.app.AppViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

/**
 * ViewModel for CrampLog screen following AppViewModel pattern (no explicit dependencies)
 * Manages UI state and handles user actions for 4-pager flow
 */
@HiltViewModel
class CrampLogViewModel @Inject constructor() : AppViewModel() {
    private val _uiState = MutableStateFlow(CrampLogUiState())
    val uiState: StateFlow<CrampLogUiState> = _uiState.asStateFlow()

    fun onPageChanged(page: Int) {
        _uiState.update { it.copy(currentPage = page) }
    }

    fun onDateSelected(date: LocalDate) {
        _uiState.update { it.copy(selectedDate = date) }
    }

    fun onSymptomSeverityChanged(severity: Int) {
        _uiState.update { it.copy(symptomSeverity = severity) }
    }

    fun onFlowIntensityChanged(intensity: Int) {
        _uiState.update { it.copy(flowIntensity = intensity) }
    }

    fun onSymptomsChanged(symptoms: List<String>) {
        _uiState.update { it.copy(symptoms = symptoms) }
    }

    fun onNotesChanged(notes: String) {
        _uiState.update { it.copy(notes = notes) }
    }

    fun onSave() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                // Reset state after save
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = null,
                        selectedDate = null,
                        symptomSeverity = 1,
                        flowIntensity = 1,
                        symptoms = emptyList(),
                        notes = "",
                        currentPage = 0
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.message ?: "Failed to save cramp log"
                    )
                }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}