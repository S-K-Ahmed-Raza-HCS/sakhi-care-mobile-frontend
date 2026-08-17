package com.buildsol.sakhicare.presentation.screen.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
class SplashViewModel @Inject constructor() : ViewModel() {

    private val _isReady = MutableSharedFlow<Boolean>()
    val isReady = _isReady.asSharedFlow()

    init {
        viewModelScope.launch {
            delay(2000.milliseconds)
            _isReady.emit(true)
        }
    }

}