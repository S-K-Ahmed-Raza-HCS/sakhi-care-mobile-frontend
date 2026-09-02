package com.buildsol.sakhicare.presentation.screen.rememberOpt

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.buildsol.sakhicare.core.presentation.app.AppViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

/**
 * Same pattern as EstimatedFertileDaysViewModel: two distinct events instead
 * of the ViewModel picking a destination, since where each choice navigates
 * to belongs to the nav graph, not this screen.
 *
 * The actual POST_NOTIFICATIONS runtime permission prompt (Android 13+) has
 * to be launched from the composable, not the ViewModel — permission
 * launchers need an Activity. See ReminderOptInScreen for that part; this
 * ViewModel only records the user's choice once the composable is done
 * asking.
 */

@HiltViewModel
class ReminderOptInViewModel @Inject constructor() : AppViewModel() {

    val uiState = ReminderOptInUiState()

    sealed interface Event {
        data object RemindersEnabled : Event
        data object Skipped : Event
    }

    private val _events = Channel<Event>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun onRemindMeClick() {
        viewModelScope.launch { _events.send(Event.RemindersEnabled) }
    }

    fun onNotNowClick() {
        viewModelScope.launch { _events.send(Event.Skipped) }
    }
}