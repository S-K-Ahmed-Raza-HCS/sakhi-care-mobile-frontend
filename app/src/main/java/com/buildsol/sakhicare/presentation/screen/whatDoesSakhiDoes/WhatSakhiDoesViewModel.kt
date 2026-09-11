package com.buildsol.sakhicare.presentation.screen.whatDoesSakhiDoes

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

class WhatSakhiDoesViewModel : AppViewModel() {

    private val _uiState = MutableStateFlow(WhatSakhiDoesUiState())
    val uiState: StateFlow<WhatSakhiDoesUiState> = _uiState.asStateFlow()

    /**
     * Channel for navigation events. Use [navigateNext] to emit events that
     * the navigation graph can listen to. Single-use buffer ensures no events
     * are lost if no one is listening at the time of emission.
     */
    private val _navigateNext = Channel<Unit>(Channel.BUFFERED)
    val navigateNext = _navigateNext.receiveAsFlow()

    /**
     * Toggles a feature selection in the UI state.
     *
     * - If the feature ID is already selected, it gets removed from the selection.
     * - If the feature ID is not selected, it gets added to the selection.
     *
     * @param id The feature ID to toggle selection for
     */
    fun onClick(id: Int) {
        _uiState.update { state ->
            val updatedSelectedIds = if (state.selectedFeatureIds.contains(id)) {
                state.selectedFeatureIds.filter { it != id }
            } else {
                state.selectedFeatureIds + id
            }
            state.copy(selectedFeatureIds = updatedSelectedIds)
        }
    }
}