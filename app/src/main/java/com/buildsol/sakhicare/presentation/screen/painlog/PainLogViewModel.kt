@file:Suppress("MemberVisibilityCanBePrivate")

package com.buildsol.sakhicare.presentation.screen.painlog

import androidx.lifecycle.viewModelScope
import com.buildsol.sakhicare.core.presentation.app.AppViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for PainLog screen – no external dependencies needed for static content.
 */
@HiltViewModel
class PainLogViewModel @Inject constructor() : AppViewModel() {
    private val _uiState = MutableStateFlow(PainLogUiState())
    val uiState: StateFlow<PainLogUiState> = _uiState.asStateFlow()

    fun onPageChanged(page: Int) {
        _uiState.update { it.copy(currentPage = page) }
    }
}
