// viewmodel/WaterLogViewModel.kt
package com.buildsol.sakhicare.presentation.screen.waterlog

import androidx.lifecycle.ViewModel
import com.buildsol.sakhicare.core.presentation.app.AppViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

@HiltViewModel
class WaterLogViewModel @Inject constructor() : AppViewModel(){

    private val _uiState = MutableStateFlow(WaterLogUiState())
    val uiState: StateFlow<WaterLogUiState> = _uiState.asStateFlow()

    fun increment() {
        _uiState.update { it.copy(level = (it.level + 1).coerceAtMost(it.max)) }
    }

    fun decrement() {
        _uiState.update { it.copy(level = (it.level - 1).coerceAtLeast(it.min)) }
    }
}