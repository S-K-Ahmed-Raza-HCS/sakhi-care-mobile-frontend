package com.buildsol.sakhicare.presentation.onboarding

import androidx.lifecycle.ViewModel
import com.buildsol.sakhicare.core.presentation.app.AppViewModel
import com.buildsol.sakhicare.presentation.screen.onboarding.ui.OnboardingEvent
import com.buildsol.sakhicare.presentation.screen.onboarding.ui.OnboardingPage
import com.buildsol.sakhicare.presentation.screen.onboarding.ui.OnboardingUiState
import com.buildsol.sakhicare.presentation.screen.onboarding.ui.OnboardingUsage
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update


@HiltViewModel
class OnboardingViewModel@Inject constructor(): AppViewModel() {

    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    fun onEvent(event: OnboardingEvent) {
        when (event) {
            is OnboardingEvent.UsageSelected -> {
                _uiState.update {
                    it.copy(
                        usage = event.usage,
                        relationship = null,
                        organizationCode = "",
                        pages = pagesFor(event.usage),
                    )
                }
            }

            is OnboardingEvent.RelationshipSelected -> {
                _uiState.update { it.copy(relationship = event.relationship) }
            }

            is OnboardingEvent.OrganizationCodeChanged -> {
                _uiState.update { it.copy(organizationCode = event.value) }
            }

            is OnboardingEvent.LastPeriodDateSelected -> {
                _uiState.update {
                    it.copy(
                        lastPeriodStartMillis = event.millis,
                        isDatePickerOpen = false,
                    )
                }
            }

            OnboardingEvent.OpenDatePicker ->
                _uiState.update { it.copy(isDatePickerOpen = true) }

            OnboardingEvent.CloseDatePicker ->
                _uiState.update { it.copy(isDatePickerOpen = false) }

            OnboardingEvent.IncrementCycleLength ->
                _uiState.update { it.copy(cycleLength = (it.cycleLength + 1).coerceAtMost(60)) }

            OnboardingEvent.DecrementCycleLength ->
                _uiState.update { it.copy(cycleLength = (it.cycleLength - 1).coerceAtLeast(15)) }

            OnboardingEvent.IncrementPeriodLength ->
                _uiState.update { it.copy(periodLength = (it.periodLength + 1).coerceAtMost(15)) }

            OnboardingEvent.DecrementPeriodLength ->
                _uiState.update { it.copy(periodLength = (it.periodLength - 1).coerceAtLeast(1)) }

            OnboardingEvent.Next -> moveNext()
            OnboardingEvent.Back -> moveBack()
            OnboardingEvent.Skip -> {
                // Hook persistence/navigation here when onboarding is skipped.
            }

            OnboardingEvent.AllowNotifications ->
                _uiState.update { it.copy(notificationsEnabled = true) }

            OnboardingEvent.NotNowNotifications ->
                _uiState.update { it.copy(notificationsEnabled = false) }
        }
    }

    private fun moveNext() {
        _uiState.update { state ->
            if (!state.canContinue) return@update state

            state.copy(
                currentPage = (state.currentPage + 1)
                    .coerceAtMost(state.pages.lastIndex)
            )
        }
    }

    private fun moveBack() {
        _uiState.update { state ->
            state.copy(
                currentPage = (state.currentPage - 1).coerceAtLeast(0)
            )
        }
    }

    private fun pagesFor(usage: OnboardingUsage): List<OnboardingPage> =
        buildList {
            add(OnboardingPage.USAGE)

            when (usage) {
                OnboardingUsage.MYSELF -> Unit
                OnboardingUsage.FAMILY_MEMBER ->
                    add(OnboardingPage.FAMILY_RELATIONSHIP)
                OnboardingUsage.ORGANIZATION ->
                    add(OnboardingPage.ORGANIZATION_CODE)
            }

            add(OnboardingPage.STARTING_POINT)
            add(OnboardingPage.ALL_SET)
            add(OnboardingPage.NOTIFICATIONS)
        }
}
