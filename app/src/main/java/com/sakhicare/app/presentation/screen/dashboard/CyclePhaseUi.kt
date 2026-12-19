package com.sakhicare.app.presentation.screen.dashboard

enum class CyclePhaseUi { Regular, Period, Fertile, Overdue }

sealed interface NextPeriodUi {
    data class InDays(val days: Int) : NextPeriodUi
    data object DueToday : NextPeriodUi
    data class Late(val days: Int) : NextPeriodUi
}

sealed interface FertileUi {
    data object Off : FertileUi
    data class On(val rangeLabel: String) : FertileUi
}

sealed interface CycleStatusState {
    data object Loading : CycleStatusState

    /** No period logged yet. */
    data object Empty : CycleStatusState

    data class Content(
        val phase: CyclePhaseUi,
        val cycleDay: Int,           // may exceed cycleLength when late
        val cycleLength: Int,
        val periodDays: Int,         // period covers cycle days 1..periodDays
        val fertileDays: IntRange?,  // cycle days of the fertile window, null when it is off
        val nextPeriod: NextPeriodUi,
        val fertile: FertileUi,
    ) : CycleStatusState
}

sealed interface CycleStatusIntent {
    data object LogClicked : CycleStatusIntent
    data object EditClicked : CycleStatusIntent
    data class FertileWindowClicked(val set : Boolean) : CycleStatusIntent
    data object FertileWindowDetailClicked : CycleStatusIntent
}

sealed interface CycleStatusEffect {
    data object NavigateToLogPeriod : CycleStatusEffect
    data object NavigateToEditCycle : CycleStatusEffect
    data object NavigateToFertileWindowDetail : CycleStatusEffect
}