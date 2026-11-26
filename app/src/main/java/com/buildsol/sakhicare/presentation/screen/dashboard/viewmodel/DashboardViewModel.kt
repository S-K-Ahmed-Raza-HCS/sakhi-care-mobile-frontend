
package com.buildsol.sakhicare.presentation.screen.dashboard.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.buildsol.sakhicare.domain.model.CompanionNote
import com.buildsol.sakhicare.domain.model.UserProfile
import com.buildsol.sakhicare.domain.usecases.CalendarMark
import com.buildsol.sakhicare.domain.usecases.GetProfileUseCase
import com.buildsol.sakhicare.domain.usecases.GetTodayCompanionNoteUseCase
import com.buildsol.sakhicare.domain.usecases.LogDayUseCase
import com.buildsol.sakhicare.domain.usecases.ObserveCalendarMarksUseCase
import com.buildsol.sakhicare.domain.usecases.ObserveCycleDataUseCase
import com.buildsol.sakhicare.domain.usecases.ObserveDayLogsUseCase
import com.buildsol.sakhicare.domain.usecases.ObserveTodayUseCase
import com.buildsol.sakhicare.domain.usecases.PeriodLogResult
import com.buildsol.sakhicare.presentation.component.DashboardHeaderUi
import com.buildsol.sakhicare.presentation.screen.dashboard.CycleDayType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import timber.log.Timber
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject

/**
 * Shown as a dialog: "Is this a new period or spotting?"
 */
data class PeriodPrompt(val dateMillis: Long)

data class DashboardState(
    val header: DashboardHeaderUi,
    val today: LocalDate,
    /** Any day with a log. Drives the streak and the quick question. */
    val loggedDays: Set<LocalDate> = emptySet(),
    /** What the week strip paints for each date. Missing key = nothing. */
    val dayTypes: Map<LocalDate, CycleDayType> = emptyMap(),
    val showQuickQuestion: Boolean = false,
    /** True only while no period has ever been logged. */
    val showSetupPrompt: Boolean = false,
    val periodPrompt: PeriodPrompt? = null,
)

sealed interface DashboardIntent {
    data class QuickAnswer(val isPeriodToday: Boolean) : DashboardIntent
    data class ResolvePrompt(val isNewPeriod: Boolean) : DashboardIntent
    data object DismissPrompt : DashboardIntent
}

sealed interface DashboardEffect {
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
    private val getTodayCompanionNoteUseCase: GetTodayCompanionNoteUseCase,
    private val clock: Clock,
) : ViewModel() {

    private val periodPrompt = MutableStateFlow<PeriodPrompt?>(null)

    private val profile = MutableStateFlow<UserProfile?>(null)

    /**
     * Today's companion note.
     * Null means the API hasn't returned a note or the request failed.
     */
    private val companionNote = MutableStateFlow<CompanionNote?>(null)

    private val _effects = Channel<DashboardEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    val state: StateFlow<DashboardState> =
        combine(
            observeDayLogs().map { logs ->
                logs.map { millisToLocalDate(it.startDateMillis) }.toSet()
            },
            observeToday(),
            observeCalendarMarks().map { marks ->
                marks.mapValues { it.value.toUi() }
            },
            // currentCycle is null until a PERIOD day exists.
            observeCycleData().map { it.currentCycle == null },

            // Combine ViewModel-local state.
            combine(
                profile,
                periodPrompt,
                companionNote,
            ) { user, prompt, note ->
                Triple(user, prompt, note)
            },
        ) { logged, today, dayTypes, noPeriodLogged, local ->

            val (user, prompt, note) = local

            Timber.e("today: $today, logged: $logged, dayTypes: $dayTypes, noPeriodLogged: $noPeriodLogged, user: $user, prompt: $prompt, note: $note")

            DashboardState(
                header = DEFAULT_HEADER.copy(
                    userName = user?.name
                        ?.takeIf { it.isNotBlank() }
                        ?: DEFAULT_HEADER.userName,

                    avatarUrl = user?.avatarUrl,

                    streakLogged = streak(logged, today),

                    // Real companion note from the API.
                    quoteLine = note?.userQuote ?: DEFAULT_HEADER.quoteLine,
                    quoteReply = note?.companionResponse ?: DEFAULT_HEADER.quoteReply,
                ),
                today = today,
                loggedDays = logged,
                dayTypes = dayTypes,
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
                val type = state.value.dayTypes[today]
                if (intent.isPeriodToday) {
                    handle(logDay.logPeriod(today))
                } else if(type == CycleDayType.Period || type == CycleDayType.PredictedPeriod){

                    logDay.logNotPeriod(today)
                }
            }

            is DashboardIntent.ResolvePrompt -> {
                val prompt = periodPrompt.value ?: return
                periodPrompt.value = null

                viewModelScope.launch {
                    logDay.resolvePeriod(
                        prompt.dateMillis,
                        intent.isNewPeriod,
                    )
                }
            }

            DashboardIntent.DismissPrompt -> {
                periodPrompt.value = null
            }
        }
    }

    private suspend fun handle(result: PeriodLogResult) {
        when (result) {
            is PeriodLogResult.NeedsConfirmation -> {
                periodPrompt.value = PeriodPrompt(result.dateMillis)
            }

            PeriodLogResult.SavedAsSpotting -> {
                _effects.send(DashboardEffect.SavedAsSpotting)
            }

            PeriodLogResult.Saved -> Unit
        }
    }

    fun navigateToProfile() {
        viewModelScope.launch {
            _effects.send(DashboardEffect.NavigateToProfile)
        }
    }

    /**
     * Call after editing the profile elsewhere.
     */
    fun refreshProfile() = loadProfile()

    private fun loadProfile() {
        viewModelScope.launch {
            // Failure is silent; the header uses DEFAULT_HEADER.
            getProfileUseCase().onSuccess {
                profile.value = it
            }
        }
    }

    /**
     * Fetch today's personalized companion note.
     */
    fun refreshCompanionNote() {
        loadCompanionNote()
    }

    private fun loadCompanionNote() {
        viewModelScope.launch {
            try {
                companionNote.value = getTodayCompanionNoteUseCase()
                Timber.tag("DashboardViewModel").e("companion note loaded: ${companionNote.value}")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Keep the dashboard usable if the API fails.
                Timber.tag("DashboardViewModel").e(e, "Failed to load companion note")
                companionNote.value = null
            }
        }
    }

    init {
        loadProfile()
        loadCompanionNote()
    }

    private companion object {
        const val STREAK_GOAL = 30

        val DEFAULT_HEADER = DashboardHeaderUi(
            userName = "Sakhi",
            quoteLine = "Hey Sakhi! How are you feeling today?",
            quoteReply = "I'm here with you. Let's take today one step at a time.",
            streakLogged = 0,
            streakGoal = STREAK_GOAL,
        )

        fun streak(
            logged: Set<LocalDate>,
            today: LocalDate,
        ): Int {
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

private fun millisToLocalDate(millis: Long): LocalDate =
    Instant.ofEpochMilli(millis)
        .atZone(ZoneId.systemDefault())
        .toLocalDate()
