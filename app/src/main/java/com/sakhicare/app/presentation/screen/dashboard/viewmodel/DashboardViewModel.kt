package com.sakhicare.app.presentation.screen.dashboard.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sakhicare.app.domain.model.CompanionNote
import com.sakhicare.app.domain.model.UserProfile
import com.sakhicare.app.domain.repository.StreakPopupRepository
import com.sakhicare.app.domain.usecases.CalendarMark
import com.sakhicare.app.domain.usecases.GetProfileUseCase
import com.sakhicare.app.domain.usecases.GetTodayCompanionNoteUseCase
import com.sakhicare.app.domain.usecases.LogDayUseCase
import com.sakhicare.app.domain.usecases.ObserveDashboardCycleDataUseCase
import com.sakhicare.app.domain.usecases.ObserveTodayUseCase
import com.sakhicare.app.domain.usecases.PeriodLogResult
import com.sakhicare.app.presentation.component.DashboardHeaderUi
import com.sakhicare.app.presentation.screen.dashboard.CycleDayType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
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
    /** Dates with a log, used by the week strip and quick question. */
    val loggedDays: Set<LocalDate> = emptySet(),
    /** What the week strip paints for each date. Missing key = nothing. */
    val dayTypes: Map<LocalDate, CycleDayType> = emptyMap(),
    val showQuickQuestion: Boolean = false,
    val estimatedPeriodStart: LocalDate? = null,
    /** True only while no period has ever been logged. */
    val showSetupPrompt: Boolean = false,
    val periodPrompt: PeriodPrompt? = null,
    /** Streak length to celebrate. Null = no popup. */
    val celebrateStreakDays: Int? = null,
)

sealed interface DashboardIntent {
    data class QuickAnswer(val isPeriodToday: Boolean) : DashboardIntent
    data class ResolvePrompt(val isNewPeriod: Boolean) : DashboardIntent
    data object DismissPrompt : DashboardIntent
    data object DismissStreakDialog : DashboardIntent
}

sealed interface DashboardEffect {
    data object SavedAsSpotting : DashboardEffect
    data object NavigateToProfile : DashboardEffect
}

@HiltViewModel
class DashboardViewModel @Inject constructor(
    observeToday: ObserveTodayUseCase,
    observeDashboardCycleData: ObserveDashboardCycleDataUseCase,
    private val getProfileUseCase: GetProfileUseCase,
    private val logDay: LogDayUseCase,
    private val getTodayCompanionNoteUseCase: GetTodayCompanionNoteUseCase,
    private val clock: Clock,
    private val streakPopupRepository: StreakPopupRepository,
) : ViewModel() {

    private val periodPrompt = MutableStateFlow<PeriodPrompt?>(null)

    private val profile = MutableStateFlow<UserProfile?>(null)

    /**
     * Today's companion note.
     * Null means the API hasn't returned a note or the request failed.
     */
    private val companionNote = MutableStateFlow<CompanionNote?>(null)

    /** Hides the pre-estimate question for the rest of today without logging a false answer. */
    private val quickQuestionDismissedDate = MutableStateFlow<LocalDate?>(null)

    private val _effects = Channel<DashboardEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    val state: StateFlow<DashboardState> =
        combine(
            observeDashboardCycleData(),
            observeToday(),
            // Combine ViewModel-local state.
            combine(
                profile,
                periodPrompt,
                companionNote,
                quickQuestionDismissedDate,
            ) { user, prompt, note, dismissedDate ->
                DashboardLocalState(user, prompt, note, dismissedDate)
            },
        ) { dashboardCycleData, today, local ->

            val user = local.user
            val prompt = local.prompt
            val note = local.note
            val logged = dashboardCycleData.logs
                .map { millisToLocalDate(it.startDateMillis) }
                .toSet()
            val dayTypes = dashboardCycleData.calendarMarks.mapValues { it.value.toUi() }

            Timber.e("today: $today, logged: $logged, dayTypes: $dayTypes, noPeriodLogged: ${dashboardCycleData.cycleData.currentCycle == null}, user: $user, prompt: $prompt, note: $note")

            DashboardState(
                header = DEFAULT_HEADER.copy(
                    userName = user?.name
                        ?.takeIf { it.isNotBlank() }
                        ?: DEFAULT_HEADER.userName,

                    avatarUrl = user?.avatarUrl,

                    streakLogged = (note?.streak?.currentStreak ?: 0).coerceAtMost(note?.streak?.maxStreak ?: STREAK_GOAL),

                    // Real companion note from the API.
                    quoteLine = note?.userQuote ?: DEFAULT_HEADER.quoteLine,
                    quoteReply = note?.companionResponse ?: DEFAULT_HEADER.quoteReply,
                    streakGoal = note?.streak?.maxStreak ?: STREAK_GOAL
                ),
                today = today,
                loggedDays = logged,
                dayTypes = dayTypes,
                estimatedPeriodStart = dashboardCycleData.estimatedPeriodStart,
                showQuickQuestion = dashboardCycleData.estimatedPeriodStart?.let { expectedStart ->
                    today !in logged && today != local.quickQuestionDismissedDate &&
                            !today.isBefore(expectedStart.minusDays(1))
                } ?: false,
                showSetupPrompt = dashboardCycleData.cycleData.currentCycle == null,
                periodPrompt = prompt,
            )
        }.combine(
            combine(companionNote, streakPopupRepository.seen) { note, seen ->
                val streak = note?.streak ?: return@combine null
                val goal = streak.maxStreak
                streak.currentStreak.coerceAtMost(goal)
                    .takeIf { !seen && goal > 0 && streak.currentStreak >= goal }
            },
        ) { dashboard, days ->
            dashboard.copy(celebrateStreakDays = days)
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
                val expectedStart = state.value.estimatedPeriodStart ?: return@launch
                if (intent.isPeriodToday) {
                    handle(logDay.logPeriod(today))
                    loadCompanionNote() // the log may have changed the streak
                } else if (today.isBefore(expectedStart)) {
                    // The question is asked one day early as a reminder. A "no" that early
                    // should not shift the estimate or create a NOT_PERIOD log.
                    quickQuestionDismissedDate.value = today
                } else {
                    logDay.logNotPeriod(today)
                    loadCompanionNote()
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
                    loadCompanionNote()
                }
            }

            DashboardIntent.DismissStreakDialog -> viewModelScope.launch {
                streakPopupRepository.setSeen(true)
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
                val note = getTodayCompanionNoteUseCase()
                companionNote.value = note
                // Streak broke or restarted: allow the next completion to celebrate again.
                note.streak?.let {
                    if (it.currentStreak < it.maxStreak) streakPopupRepository.setSeen(false)
                }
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

    }
}

private fun CalendarMark.toUi(): CycleDayType = when (this) {
    CalendarMark.PERIOD -> CycleDayType.Period
    CalendarMark.PREDICTED_PERIOD -> CycleDayType.PredictedPeriod
    CalendarMark.FERTILE -> CycleDayType.OvulationWindow
    CalendarMark.SPOTTING -> CycleDayType.Spotting
}

private data class DashboardLocalState(
    val user: UserProfile?,
    val prompt: PeriodPrompt?,
    val note: CompanionNote?,
    val quickQuestionDismissedDate: LocalDate?,
)

private fun millisToLocalDate(millis: Long): LocalDate =
    Instant.ofEpochMilli(millis)
        .atZone(ZoneId.systemDefault())
        .toLocalDate()