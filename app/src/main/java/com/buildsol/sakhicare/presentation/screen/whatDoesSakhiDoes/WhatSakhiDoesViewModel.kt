package com.buildsol.sakhicare.presentation.screen.whatDoesSakhiDoes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.buildsol.sakhicare.core.presentation.app.AppViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

class WhatSakhiDoesViewModel : AppViewModel() {

    private val _uiState = MutableStateFlow(WhatSakhiDoesUiState())
    val uiState: StateFlow<WhatSakhiDoesUiState> = _uiState.asStateFlow()

    private val _navigateNext = Channel<Unit>(Channel.BUFFERED)
    val navigateNext = _navigateNext.receiveAsFlow()

    fun onClick(id:Int){
        if(_uiState.value.selectedFeatureIds.contains(id)){
            _uiState.value = _uiState.value.copy(
                selectedFeatureIds = _uiState.value.selectedFeatureIds.filter { it != id }
            )
        }else{
            _uiState.value = _uiState.value.copy(
                selectedFeatureIds = _uiState.value.selectedFeatureIds + id
            )
        }
    }
}