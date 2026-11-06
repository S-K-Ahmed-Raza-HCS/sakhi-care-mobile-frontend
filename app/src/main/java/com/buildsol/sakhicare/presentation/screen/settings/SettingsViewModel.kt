package com.buildsol.sakhicare.presentation.screen.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.buildsol.sakhicare.domain.usecases.GetProfileUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val getProfileUseCase: GetProfileUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState = _uiState.asStateFlow()

    private val _events = Channel<SettingsEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private var getProfileJob: Job? = null

    fun onAction(action: SettingsAction) {
        when (action) {
            SettingsAction.Refresh -> getProfile()
            SettingsAction.BackClicked -> sendEvent(SettingsEvent.NavigateBack)
            SettingsAction.EditProfileClicked -> sendEvent(SettingsEvent.NavigateToEditProfile)
            SettingsAction.AddAccountClicked -> sendEvent(SettingsEvent.NavigateToAddAccount)
            SettingsAction.HelpSupportClicked -> sendEvent(SettingsEvent.NavigateToHelpSupport)
            SettingsAction.PrivacyClicked -> sendEvent(SettingsEvent.NavigateToPrivacy)
            SettingsAction.TermsClicked -> sendEvent(SettingsEvent.NavigateToTerms)
        }
    }

    private fun getProfile() {
        getProfileJob?.cancel()
        getProfileJob = viewModelScope.launch {
            val result = getProfileUseCase()
            ensureActive()
            // On failure keep whatever header we already have
            result.onSuccess { profile -> _uiState.update { it.copy(profile = profile) } }
        }
    }

    private fun sendEvent(event: SettingsEvent) {
        viewModelScope.launch { _events.send(event) }
    }
}