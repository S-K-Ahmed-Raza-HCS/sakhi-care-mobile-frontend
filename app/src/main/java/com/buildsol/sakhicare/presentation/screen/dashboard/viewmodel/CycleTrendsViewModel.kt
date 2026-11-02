package com.buildsol.sakhicare.presentation.screen.dashboard.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.buildsol.sakhicare.presentation.screen.dashboard.CycleBarUi
import com.buildsol.sakhicare.presentation.screen.dashboard.CycleTrendsEffect
import com.buildsol.sakhicare.presentation.screen.dashboard.CycleTrendsEffect.*
import com.buildsol.sakhicare.presentation.screen.dashboard.CycleTrendsIntent
import com.buildsol.sakhicare.presentation.screen.dashboard.CycleTrendsState
import com.buildsol.sakhicare.domain.model.Cycle
import com.buildsol.sakhicare.domain.model.CycleTrends
import com.buildsol.sakhicare.domain.usecases.GetCycleTrendsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.ZoneId
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class CycleTrendsViewModel @Inject constructor(
    getCycleTrends: GetCycleTrendsUseCase,
) : ViewModel() {

    private val selectedIndex = MutableStateFlow<Int?>(null)

    val state: StateFlow<CycleTrendsState> =
        combine(getCycleTrends(), selectedIndex) { trends, selected ->
            trends.toState(selected)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = CycleTrendsState.Loading,
        )

    private val _effects = Channel<CycleTrendsEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    fun onIntent(intent: CycleTrendsIntent) {
        when (intent) {
            is CycleTrendsIntent.BarClicked ->
                // Tapping the selected bar again clears the selection.
                selectedIndex.update { current -> if (current == intent.index) null else intent.index }

            CycleTrendsIntent.InsightsClicked ->
                viewModelScope.launch { _effects.send(NavigateToInsights) }
        }
    }
}

private fun CycleTrends.toState(selected: Int?): CycleTrendsState = when (this) {
    is CycleTrends.Locked -> CycleTrendsState.Locked(logged, required)
    is CycleTrends.Unlocked -> CycleTrendsState.Content(
        bars = cycles.map { it.toUi() },
        averageDays = averageLengthDays,
        freeDays = freeDays,
        selectedIndex = selected?.takeIf { it in cycles.indices },
    )
}

private fun Cycle.toUi(): CycleBarUi {
    val locale = Locale.getDefault()
    val month = DateTimeFormatter.ofPattern("MMM", locale)
    val monthDay = DateTimeFormatter.ofPattern("MMM d", locale)
    return CycleBarUi(
        lengthDays = lengthDays,
        axisLabel = "${month.format(millisToLocalDate(startDateMillis))}–${month.format(millisToLocalDate(nextStartDateMillis))}",
        rangeLabel = "${monthDay.format(millisToLocalDate(startDateMillis))} – ${monthDay.format(millisToLocalDate(nextStartDateMillis))}",
    )
}

private fun millisToLocalDate(millis: Long) = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()