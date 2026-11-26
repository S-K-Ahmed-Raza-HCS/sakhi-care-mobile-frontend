package com.buildsol.sakhicare.presentation.screen.splash

sealed interface SplashStartupState {

    data object Loading : SplashStartupState

    data object Continue : SplashStartupState

    data class Maintenance(
        val message: String
    ) : SplashStartupState

    data object ForceUpdate : SplashStartupState

    data object SoftUpdate : SplashStartupState

    data class Error(
        val message: String
    ) : SplashStartupState
}

data class SplashUiState(
    val loading: Boolean = true,
    val isAuthenticated: Boolean = false,
    val isOnboardingCompleted: Boolean = false,
    val startupState: SplashStartupState = SplashStartupState.Loading
)