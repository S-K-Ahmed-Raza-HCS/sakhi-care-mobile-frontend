package com.buildsol.sakhicare.presentation.screen.trackingPrefence

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.buildsol.sakhicare.core.presentation.app.AppViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TrackingPreferencesViewModel : AppViewModel() {

    private val _uiState = MutableStateFlow(TrackingPreferencesUiState())
    val uiState: StateFlow<TrackingPreferencesUiState> = _uiState.asStateFlow()

    private val _navigateNext = Channel<Unit>(Channel.BUFFERED)
    val navigateNext = _navigateNext.receiveAsFlow()

    fun onOptionToggled(id: String) {
        _uiState.update { state ->
            state.copy(
                options = state.options.map { option ->
                    if (option.id == id) option.copy(selected = !option.selected) else option
                },
            )
        }
    }

    fun onContinueClick() {
        viewModelScope.launch { _navigateNext.send(Unit) }
    }
}
