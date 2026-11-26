package com.buildsol.sakhicare.presentation.screen.profile


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.buildsol.sakhicare.domain.model.UserProfile
import com.buildsol.sakhicare.domain.usecases.DeleteAccountUseCase
import com.buildsol.sakhicare.domain.usecases.GetProfileUseCase
import com.buildsol.sakhicare.domain.usecases.LogoutUseCase
import com.buildsol.sakhicare.domain.usecases.UpdateProfileUseCase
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
import com.buildsol.sakhicare.domain.model.Result
import java.util.Locale

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val getProfileUseCase: GetProfileUseCase,
    private val updateProfileUseCase: UpdateProfileUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val deleteAccountUseCase: DeleteAccountUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState = _uiState.asStateFlow()

    private val _events = Channel<ProfileEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private var getProfileJob: Job? = null
    private var accountActionJob: Job? = null

    init {
        getProfile()
    }

    fun onAction(action: ProfileAction) {
        when (action) {
            ProfileAction.BackClicked -> sendEvent(ProfileEvent.NavigateBack)
            is ProfileAction.NameChanged -> _uiState.update { it.copy(name = action.value.capitalize(
                Locale.ROOT)) }
            is ProfileAction.AgeChanged -> _uiState.update {
                it.copy(age = action.value.filter(Char::isDigit).take(3))
            }
            ProfileAction.SaveClicked -> saveProfile()
            ProfileAction.RetryClicked -> getProfile()
            ProfileAction.LogoutClicked -> runAccountAction {
                logoutUseCase()

            }
            ProfileAction.DeleteAccountClicked -> runAccountAction {
                deleteAccountUseCase()
            }
        }
    }

    private fun getProfile() {
        getProfileJob?.cancel()
        getProfileJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            val result = getProfileUseCase()
            // If this job was cancelled while the use case was running (and the use case
            // swallowed the cancellation into a Result), don't let the stale result touch the state.
            ensureActive()

            result.fold(
                onSuccess = { profile -> _uiState.update { it.withLoaded(profile) } },
                onFailure = { exception ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = exception.message ?: "Unable to load profile"
                        )
                    }
                }
            )
        }
    }

    private fun saveProfile() {
        val state = _uiState.value
        val changes = state.pendingChanges
        if (!state.canSave || changes == null) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            updateProfileUseCase(changes).fold(
                onSuccess = { updated ->
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            profile = updated,
                            name = updated.name,
                            age = updated.age?.toString().orEmpty()
                        )
                    }
                    launch{ _events.send(ProfileEvent.ShowMessage("Profile updated")) }
                },
                onFailure = { exception ->
                    _uiState.update { it.copy(isSaving = false) }
                    launch{
                        _events.send(
                            ProfileEvent.ShowMessage(
                                exception.message ?: "Unable to update profile"
                            )
                        )
                    }
                }
            )
        }
    }

    private fun runAccountAction(block: suspend () -> Result<Unit>) {
        if (_uiState.value.isBusy) return

        accountActionJob?.cancel()
        accountActionJob = viewModelScope.launch {
            _uiState.update { it.copy(isAccountActionRunning = true) }

            block().fold(
                // Stay "busy" on success so nothing can be tapped while we navigate away
                onSuccess = {
                    launch {
                        _events.send(ProfileEvent.NavigateToSignIn)
                    }
                },
                onFailure = { exception ->
                    _uiState.update { it.copy(isAccountActionRunning = false) }
                    launch {
                        _events.send(
                            ProfileEvent.ShowMessage(exception.message ?: "Something went wrong")
                        )
                    }
                }
            )
        }
    }

    private fun sendEvent(event: ProfileEvent) {
        viewModelScope.launch { _events.send(event) }
    }

    /** A reload must not wipe what the user is currently typing. */
    private fun ProfileUiState.withLoaded(profile: UserProfile): ProfileUiState = copy(
        isLoading = false,
        error = null,
        profile = profile,
        name = if (hasDraftEdits) name else profile.name,
        age = if (hasDraftEdits) age else profile.age?.toString().orEmpty()
    )
}