package com.buildsol.sakhicare.presentation.screen.dashboard


data class CycleBarUi(
    val lengthDays: Int,
    val axisLabel: String,
    val rangeLabel: String,
)

sealed interface CycleTrendsState {
    data object Loading : CycleTrendsState

    data class Locked(val logged: Int, val required: Int) : CycleTrendsState

    data class Content(
        val bars: List<CycleBarUi>,
        val averageDays: Int,
        val freeDays: Int?,
        val selectedIndex: Int?,
    ) : CycleTrendsState
}

sealed interface CycleTrendsIntent {
    data class BarClicked(val index: Int) : CycleTrendsIntent
    data object InsightsClicked : CycleTrendsIntent
}

sealed interface CycleTrendsEffect {
    data object NavigateToInsights : CycleTrendsEffect
}



