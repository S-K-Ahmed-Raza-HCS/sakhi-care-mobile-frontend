package com.buildsol.sakhicare.presentation.screen.dashboard.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.buildsol.sakhicare.domain.model.UserProfile
import com.buildsol.sakhicare.domain.usecases.CalendarMark
import com.buildsol.sakhicare.domain.usecases.GetProfileUseCase
import com.buildsol.sakhicare.domain.usecases.LogDayUseCase
import com.buildsol.sakhicare.domain.usecases.ObserveCalendarMarksUseCase
import com.buildsol.sakhicare.domain.usecases.ObserveCycleDataUseCase
import com.buildsol.sakhicare.domain.usecases.ObserveDayLogsUseCase
import com.buildsol.sakhicare.domain.usecases.ObserveTodayUseCase
import com.buildsol.sakhicare.domain.usecases.PeriodLogResult
import com.buildsol.sakhicare.presentation.component.DashboardHeaderUi
import com.buildsol.sakhicare.presentation.screen.dashboard.CycleDayType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject

/** Shown as a dialog: "Is this a new period or spotting?" */
data class PeriodPrompt(val dateMillis: Long)

data class DashboardState(
    val header: DashboardHeaderUi,
    val today: LocalDate,
    /** Any day with a log. Drives the streak and the quick question, not the strip colours. */
    val loggedDays: Set<LocalDate> = emptySet(),
    /** What the week strip paints for each date. Missing key = nothing. */
    val dayTypes: Map<LocalDate, CycleDayType> = emptyMap(),
    val showQuickQuestion: Boolean = false,
    /** Setup prompt: true only while no period has ever been logged. Defaults false so it never flashes while data loads. */
    val showSetupPrompt: Boolean = false,
    val periodPrompt: PeriodPrompt? = null,
)

sealed interface DashboardIntent {
    /** Answer to "Is your period today?" */
    data class QuickAnswer(val isPeriodToday: Boolean) : DashboardIntent

    /** Resolves the open [PeriodPrompt]. */
    data class ResolvePrompt(val isNewPeriod: Boolean) : DashboardIntent

    /** Outside tap or back press on the dialog: save nothing. */
    data object DismissPrompt : DashboardIntent
}

sealed interface DashboardEffect {
    /** User said "period" but it was too close to the last one, so it was saved as spotting. */
    data object SavedAsSpotting : DashboardEffect
    data object NavigateToProfile : DashboardEffect
}

@HiltViewModel
class DashboardViewModel @Inject constructor(
    observeDayLogs: ObserveDayLogsUseCase,
    observeToday: ObserveTodayUseCase,
    observeCalendarMarks: ObserveCalendarMarksUseCase,
    observeCycleData: ObserveCycleDataUseCase,
    private val getProfileUseCase: GetProfileUseCase,
    private val logDay: LogDayUseCase,
    private val clock: Clock,
) : ViewModel() {

    // Dialog is state, not a one-shot effect, so it survives rotation and is never dropped.
    private val periodPrompt = MutableStateFlow<PeriodPrompt?>(null)

    /** Null until the fetch lands, and on failure: the header keeps falling back to DEFAULT_HEADER. */
    private val profile = MutableStateFlow<UserProfile?>(null)

    private val _effects = Channel<DashboardEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    val state: StateFlow<DashboardState> =
        combine(
            observeDayLogs().map { logs -> logs.map { millisToLocalDate(it.startDateMillis) }.toSet() },
            observeToday(),
            observeCalendarMarks().map { marks -> marks.mapValues { it.value.toUi() } },
            // currentCycle is null until a PERIOD day exists, so this is "has she logged once".
            observeCycleData().map { it.currentCycle == null },
            // combine() has no typed overload past 5 flows, so the two ViewModel-local ones fold together.
            combine(profile, periodPrompt) { user, prompt -> user to prompt },
        ) { logged, today, dayTypes, noPeriodLogged, local ->
            val (user, prompt) = local
            DashboardState(
                header = DEFAULT_HEADER.copy(
                    userName = user?.name?.takeIf { it.isNotBlank() } ?: DEFAULT_HEADER.userName,
                    avatarUrl = user?.avatarUrl,
                    streakLogged = streak(logged, today),
                ),
                today = today,
                loggedDays = logged,
                dayTypes = dayTypes,
                // Derived from data, so the answer persists without a separate store.
                showQuickQuestion = today !in logged,
                showSetupPrompt = noPeriodLogged,
                periodPrompt = prompt,
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DashboardState(
                header = DEFAULT_HEADER,
                today = LocalDate.now(clock),
            ),
        )


    fun onIntent(intent: DashboardIntent) {
        when (intent) {
            is DashboardIntent.QuickAnswer -> viewModelScope.launch {
                val today = LocalDate.now(clock)
                if (intent.isPeriodToday) handle(logDay.logPeriod(today))
                else logDay.logNotPeriod(today)
            }

            is DashboardIntent.ResolvePrompt -> {
                val prompt = periodPrompt.value ?: return
                periodPrompt.value = null
                viewModelScope.launch { logDay.resolvePeriod(prompt.dateMillis, intent.isNewPeriod) }
            }

            DashboardIntent.DismissPrompt -> periodPrompt.value = null
        }
    }

    private suspend fun handle(result: PeriodLogResult) {
        when (result) {
            is PeriodLogResult.NeedsConfirmation -> periodPrompt.value = PeriodPrompt(result.dateMillis)
            PeriodLogResult.SavedAsSpotting -> _effects.send(DashboardEffect.SavedAsSpotting)
            PeriodLogResult.Saved -> Unit
        }
    }

    fun navigateToProfile(){
        viewModelScope.launch {
            _effects.send(DashboardEffect.NavigateToProfile)
        }
    }

    /** Call after editing the profile elsewhere so the header picks up a new name or avatar. */
    fun refreshProfile() = loadProfile()

    private fun loadProfile() {
        viewModelScope.launch {
            // A failure is silent on purpose: the header falls back to DEFAULT_HEADER.
            getProfileUseCase().onSuccess { profile.value = it }
        }
    }

    init {
        loadProfile()
    }

    private companion object {
        const val STREAK_GOAL = 30

        // userName / avatarUrl come from the profile; the quote still needs a real source.
        val DEFAULT_HEADER = DashboardHeaderUi(
            userName = "Sakhi",
            quoteLine = "Ugh, these cramps are real.",
            quoteReply = "Noted the cramps today \u2014 go easy on yourself.",
            streakLogged = 0,
            streakGoal = STREAK_GOAL,
        )

        fun streak(logged: Set<LocalDate>, today: LocalDate): Int {
            var day = if (today in logged) today else today.minusDays(1)
            var count = 0
            while (day in logged && count < STREAK_GOAL) {
                count++
                day = day.minusDays(1)
            }
            return count
        }
    }
}

private fun CalendarMark.toUi(): CycleDayType = when (this) {
    CalendarMark.PERIOD -> CycleDayType.Period
    CalendarMark.PREDICTED_PERIOD -> CycleDayType.PredictedPeriod
    CalendarMark.FERTILE -> CycleDayType.OvulationWindow
    CalendarMark.SPOTTING -> CycleDayType.Spotting
}

private fun millisToLocalDate(millis: Long) = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()