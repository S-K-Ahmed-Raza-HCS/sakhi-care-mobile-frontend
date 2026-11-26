package com.buildsol.sakhicare.presentation.screen.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.buildsol.sakhicare.BuildConfig
import com.buildsol.sakhicare.data.local.datastore.SessionDataSource
import com.buildsol.sakhicare.domain.model.Result
import com.buildsol.sakhicare.domain.model.StartupDecision
import com.buildsol.sakhicare.domain.usecases.CheckAppConfigUseCase
import com.buildsol.sakhicare.domain.usecases.SyncResUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val checkAppConfigUseCase: CheckAppConfigUseCase,
    private val syncResUseCase: SyncResUseCase,
    private val sessionDataSource: SessionDataSource
) : ViewModel() {

    private val _state = MutableStateFlow(
        SplashUiState()
    )

    val state = _state.asStateFlow()

    init {
        initialize()
    }

    fun initialize() {

        viewModelScope.launch {

            _state.update {
                it.copy(
                    loading = true,
                    startupState = SplashStartupState.Loading
                )
            }

            when (val result = checkAppConfigUseCase(currentAppVersion = BuildConfig.VERSION_NAME))
            {
                is Result.Failure -> {
                    _state.update {
                        it.copy(
                            loading = false,
                            startupState = SplashStartupState.Error(
                                result.error.message
                            )
                        )
                    }
                    return@launch
                }

                is Result.Success -> {

                    when (val decision = result.value) {

                        is StartupDecision.Maintenance -> {
                            _state.update {
                                it.copy(
                                    loading = false,
                                    startupState =
                                        SplashStartupState.Maintenance(
                                            decision.message
                                        )
                                )
                            }
                            return@launch
                        }

                        StartupDecision.ForceUpdate -> {
                            _state.update {
                                it.copy(
                                    loading = false,
                                    startupState =
                                        SplashStartupState.ForceUpdate
                                )
                            }
                            return@launch
                        }

                        StartupDecision.SoftUpdate -> {
                            _state.update {
                                it.copy(
                                    loading = false,
                                    startupState =
                                        SplashStartupState.SoftUpdate
                                )
                            }
                            return@launch
                        }

                        StartupDecision.Continue -> {
                            // Continue startup
                        }
                    }
                }
            }

            val isAuthenticated = sessionDataSource
                .isAuthenticated()
                .first()

            println("isAuthenticated: $isAuthenticated")

            val isOnboardingCompleted = sessionDataSource
                .isOnboardingCompleted()
                .first()

            _state.update {
                it.copy(
                    isAuthenticated = isAuthenticated,
                    isOnboardingCompleted = isOnboardingCompleted
                )
            }

            when (val result = syncResUseCase()) {
                is Result.Success -> {
                    _state.update {
                        it.copy(
                            loading = false,
                            startupState =
                                SplashStartupState.Continue
                        )
                    }
                }
                is Result.Failure -> {
                    _state.update {
                        it.copy(
                            loading = false,
                            startupState =
                                SplashStartupState.Error(
                                    result.error.message
                                )
                        )
                    }
                }
            }
        }
    }
}