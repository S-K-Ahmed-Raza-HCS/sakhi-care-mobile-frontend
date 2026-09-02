package com.buildsol.sakhicare.presentation.screen.estimatedFertileDays

import androidx.lifecycle.viewModelScope
import com.buildsol.sakhicare.core.presentation.app.AppViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

/**
 * NOTE: this assumes AppViewModel extends androidx.lifecycle.ViewModel (so
 * viewModelScope is available). If AppViewModel already has its own
 * event/navigation mechanism, swap the Channel below for that instead —
 * paste AppViewModel and I'll adjust this to match it exactly.
 *
 * "Yes, show me" and "Not now" are deliberately two distinct events rather
 * than the ViewModel deciding a destination itself — where each one
 * navigates to belongs to the nav graph, not this screen (single
 * responsibility: this ViewModel only reports what the user chose).
 */
@HiltViewModel
class EstimatedFertileDaysViewModel @Inject constructor() : AppViewModel() {

    sealed interface Event {
        data object ShowFertileView : Event
        data object Skip : Event
    }

    private val _events = Channel<Event>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun onShowMeClick() {
        viewModelScope.launch { _events.send(Event.ShowFertileView) }
    }

    fun onNotNowClick() {
        viewModelScope.launch { _events.send(Event.Skip) }
    }
}