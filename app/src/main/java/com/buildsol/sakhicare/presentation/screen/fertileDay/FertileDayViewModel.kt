package com.buildsol.sakhicare.presentation.screen.fertileDay

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.buildsol.sakhicare.core.presentation.app.AppViewModel
import com.buildsol.sakhicare.presentation.screen.estimatedFertileDays.FertileWindowProvider
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Replaces the previous FertileDayViewModel + FertileWindowReadyViewModel
 * pair. Still depends on FertileWindowProvider as an abstraction
 * (Dependency Inversion), still single-responsibility (owns only this
 * screen's state) — it just owns the whole Building -> Ready transition
 * instead of splitting it across two ViewModels connected by a Koin
 * parametersOf hand-off.
 */

@HiltViewModel
class FertileDayViewModel @Inject constructor(
    private val fertileWindowProvider: FertileWindowProvider,
) : AppViewModel() {

    private val _uiState = MutableStateFlow(FertileDayUiState())
    val uiState: StateFlow<FertileDayUiState> = _uiState.asStateFlow()

    private val _navigateNext = Channel<Unit>(Channel.BUFFERED)
    val navigateNext = _navigateNext.receiveAsFlow()

    init {
        loadEstimatedWindow()
    }

    private fun loadEstimatedWindow() {
        _uiState.update { it.copy(status = FertileWindowStatus.Building) }
        viewModelScope.launch {
            val window = fertileWindowProvider.getEstimatedWindow()
            _uiState.update { it.copy(status = FertileWindowStatus.Ready(window)) }
        }
    }
    fun onContinueClick() {
        viewModelScope.launch { _navigateNext.send(Unit) }
    }
}