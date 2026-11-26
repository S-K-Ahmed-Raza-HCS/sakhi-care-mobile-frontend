package com.buildsol.sakhicare.presentation.screen.dashboard.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.buildsol.sakhicare.domain.model.CyclePhase
import com.buildsol.sakhicare.domain.model.CycleStatus
import com.buildsol.sakhicare.domain.model.FertileWindow
import com.buildsol.sakhicare.domain.usecases.GetCycleStatusUseCase
import com.buildsol.sakhicare.domain.usecases.SetFertileWindowEnabledUseCase
import com.buildsol.sakhicare.presentation.screen.dashboard.CyclePhaseUi
import com.buildsol.sakhicare.presentation.screen.dashboard.CycleStatusEffect
import com.buildsol.sakhicare.presentation.screen.dashboard.CycleStatusIntent
import com.buildsol.sakhicare.presentation.screen.dashboard.CycleStatusState
import com.buildsol.sakhicare.presentation.screen.dashboard.FertileUi
import com.buildsol.sakhicare.presentation.screen.dashboard.NextPeriodUi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class CycleStatusViewModel @Inject constructor(
    getCycleStatus: GetCycleStatusUseCase,
    private val setFertileWindowEnabled: SetFertileWindowEnabledUseCase,
) : ViewModel() {

    val state: StateFlow<CycleStatusState> =
        getCycleStatus()
            .map { it.toState() }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = CycleStatusState.Loading,
            )

    private val _effects = Channel<CycleStatusEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    fun onIntent(intent: CycleStatusIntent) {
        when (intent) {
            CycleStatusIntent.LogClicked ->
                viewModelScope.launch { _effects.send(CycleStatusEffect.NavigateToLogPeriod) }

            CycleStatusIntent.EditClicked ->
                viewModelScope.launch { _effects.send(CycleStatusEffect.NavigateToEditCycle) }

            CycleStatusIntent.FertileWindowClicked ->
                viewModelScope.launch { setFertileWindowEnabled(true) }

            CycleStatusIntent.FertileWindowDetailClicked ->
                viewModelScope.launch { _effects.send(CycleStatusEffect.NavigateToFertileWindowDetail) }
        }
    }

    fun navigateToLogPeriod() {
        viewModelScope.launch {
            _effects.send(CycleStatusEffect.NavigateToLogPeriod)
        }
    }
}


private fun CycleStatus.toState(): CycleStatusState = when (this) {
    CycleStatus.Empty -> CycleStatusState.Empty
    is CycleStatus.Active -> CycleStatusState.Content(
        phase = phase.toUi(),
        cycleDay = cycleDay,
        cycleLength = cycleLengthDays,
        periodDays = periodLengthDays,
        fertileDays = fertileWindow?.let { it.startDay..it.endDay },
        nextPeriod = when {
            daysUntilNextPeriod > 0 -> NextPeriodUi.InDays(daysUntilNextPeriod)
            daysUntilNextPeriod == 0 -> NextPeriodUi.DueToday
            else -> NextPeriodUi.Late(-daysUntilNextPeriod)
        },
        fertile = fertileWindow?.let { FertileUi.On(it.toRangeLabel()) } ?: FertileUi.Off,
    )
}

private fun CyclePhase.toUi(): CyclePhaseUi = when (this) {
    CyclePhase.Regular -> CyclePhaseUi.Regular
    CyclePhase.Period -> CyclePhaseUi.Period
    CyclePhase.Fertile -> CyclePhaseUi.Fertile
    CyclePhase.Overdue -> CyclePhaseUi.Overdue
}

private fun FertileWindow.toRangeLabel(): String {
    val fmt = DateTimeFormatter.ofPattern("d MMM", Locale.getDefault())
    return "${fmt.format(millisToLocalDate(startMillis))} – ${fmt.format(millisToLocalDate(endMillis))}"
}

private fun millisToLocalDate(millis: Long) = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()