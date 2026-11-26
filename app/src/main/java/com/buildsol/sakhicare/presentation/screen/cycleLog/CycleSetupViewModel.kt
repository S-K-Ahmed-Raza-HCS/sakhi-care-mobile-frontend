package com.buildsol.sakhicare.presentation.screen.cycleLog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.buildsol.sakhicare.domain.usecases.LogDayUseCase
import com.buildsol.sakhicare.domain.usecases.SetFertileWindowEnabledUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CycleSetupViewModel @Inject constructor(
    private val logDay: LogDayUseCase,
    private val setFertileDaysUseCase: SetFertileWindowEnabledUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(CycleSetupState())
    val state: StateFlow<CycleSetupState> = _state.asStateFlow()

    private val _effects = Channel<CycleSetupEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    fun onIntent(intent: CycleSetupIntent) {
        when (intent) {
            is CycleSetupIntent.PregnantChanged ->
                _state.update { it.copy(isPregnant = intent.value) }

            is CycleSetupIntent.LastPeriodSelected ->
                _state.update { it.copy(lastPeriodStart = intent.date) }

            is CycleSetupIntent.CycleLengthChanged -> _state.update {
                it.copy(
                    cycleLength = (it.cycleLength + intent.delta)
                        .coerceIn(CycleSetupLimits.CYCLE_MIN, CycleSetupLimits.CYCLE_MAX)
                )
            }

            is CycleSetupIntent.PeriodLengthChanged -> _state.update {
                it.copy(
                    periodLength = (it.periodLength + intent.delta)
                        .coerceIn(CycleSetupLimits.PERIOD_MIN, CycleSetupLimits.PERIOD_MAX)
                )
            }

            CycleSetupIntent.ContinueClicked -> {
                logThePeriod()
                _state.update {
                    if (!it.canContinue) it
                    else it.copy(
                        step = if (it.isPregnant) CycleSetupStep.Congratulations
                        else CycleSetupStep.FertileDays
                    )
                }
            }

            is CycleSetupIntent.FertileDaysChosen -> {
                _state.update { it.copy(showFertileDays = intent.show ) }
               viewModelScope.launch {
                   setFertileDaysUseCase(intent.show)
               }
                send(CycleSetupEffect.NavigateHome)
            }

            CycleSetupIntent.BackClicked ->
                if (_state.value.step == CycleSetupStep.Form) send(CycleSetupEffect.NavigateBack)
                else _state.update { it.copy(step = CycleSetupStep.Form) }

            CycleSetupIntent.ReturnHomeClicked -> {
                send(CycleSetupEffect.NavigateHome)
            }
        }
    }

    private fun send(effect: CycleSetupEffect) {
        viewModelScope.launch { _effects.send(effect) }
    }

    private fun logThePeriod(){
        val state = _state.value
        val date = state.lastPeriodStart ?: return
        viewModelScope.launch {
            logDay.logPeriod(date)
        }
    }
}