package com.buildsol.sakhicare.presentation.screen.estimatedFertileDays

import androidx.lifecycle.viewModelScope
import com.buildsol.sakhicare.core.presentation.app.AppViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

/**
 * Step 3 of the onboarding flow.
 *
 * totalSteps = 6 reflects the full onboarding flow:
 * 1. What Sakhi does
 * 2. Tracking preferences
 * 3. Estimated fertile days (this screen)
 * 4. Fertile day view
 * 5. Reminder opt-in
 * 6. Privacy policy (initial screen)
 *
 * NOTE: If the flow changes, update totalSteps in ALL onboarding screens
 * consistently to avoid step counter mismatches.
 *
 * "Yes, show me" and "Not now" are deliberately two distinct events rather
 * than the ViewModel deciding a destination itself — where each choice
 * navigates to belongs to the nav graph, not this screen (single
 * responsibility: this ViewModel only reports what the user chose).
 */
@HiltViewModel
class EstimatedFertileDaysViewModel @Inject constructor() : AppViewModel() {

    sealed interface Event {
        data object ShowFertileView : Event
        data object Skip : Event
    }

    /**
     * Channel for navigation events. Use [events] to listen for user choices.
     * The navigation graph decides where each event navigates (single responsibility).
     */
    private val _events = Channel<Event>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    /**
     * User selected to see the estimated fertile view.
     * Emits [Event.ShowFertileView] for the nav graph to handle.
     */
    fun onShowMeClick() {
        viewModelScope.launch { _events.send(Event.ShowFertileView) }
    }

    /**
     * User chose to skip seeing the estimated fertile view.
     * Emits [Event.Skip] for the nav graph to handle.
     */
    fun onNotNowClick() {
        viewModelScope.launch { _events.send(Event.Skip) }
    }
}