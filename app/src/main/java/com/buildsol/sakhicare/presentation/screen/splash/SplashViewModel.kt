package com.buildsol.sakhicare.presentation.screen.splash

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.buildsol.sakhicare.data.local.datastore.SessionDataSource
import com.buildsol.sakhicare.domain.usecases.SyncTextsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds
import com.buildsol.sakhicare.domain.model.Result
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val syncTextsUseCase: SyncTextsUseCase,
    private val sessionDataSource: SessionDataSource
) : ViewModel() {

    private val _state = MutableStateFlow(SplashUiState())
    val state = _state.asStateFlow()

    init {
        initialize()
    }

    private fun initialize() {
        viewModelScope.launch {

            _state.update {
                it.copy(loading = true)
            }

            val isAuthenticated = sessionDataSource
                .isAuthenticated()
                .first()

            _state.update {
                it.copy(
                    isAuthenticated = isAuthenticated
                )
            }

            when (val result = syncTextsUseCase()) {

                is Result.Success -> {
                    _state.update {
                        it.copy(loading = false)
                    }
                }

                is Result.Failure -> {
                    _state.update {
                        it.copy(
                            loading = false,
                            error = result.error.message
                        )
                    }
                }
            }
        }
    }
}