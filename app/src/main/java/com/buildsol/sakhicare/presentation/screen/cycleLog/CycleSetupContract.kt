package com.buildsol.sakhicare.presentation.screen.cycleLog

import java.time.LocalDate

enum class CycleSetupStep { Form, FertileDays, Congratulations }

object CycleSetupLimits {
    const val CYCLE_MIN = 20
    const val CYCLE_MAX = 45
    const val PERIOD_MIN = 1
    const val PERIOD_MAX = 10
}

data class CycleSetupState(
    val step: CycleSetupStep = CycleSetupStep.Form,
    val isPregnant: Boolean = false,
    val lastPeriodStart: LocalDate? = null,
    val cycleLength: Int = 28,
    val periodLength: Int = 5,
    val showFertileDays: Boolean? = null,
) {
    val canContinue: Boolean get() = lastPeriodStart != null
}

sealed interface CycleSetupIntent {
    data class PregnantChanged(val value: Boolean) : CycleSetupIntent
    data class LastPeriodSelected(val date: LocalDate) : CycleSetupIntent
    data class CycleLengthChanged(val delta: Int) : CycleSetupIntent
    data class PeriodLengthChanged(val delta: Int) : CycleSetupIntent
    data object ContinueClicked : CycleSetupIntent
    data class FertileDaysChosen(val show: Boolean) : CycleSetupIntent
    data object BackClicked : CycleSetupIntent
    data object ReturnHomeClicked : CycleSetupIntent
}

sealed interface CycleSetupEffect {
    data object NavigateHome : CycleSetupEffect
    data object NavigateBack : CycleSetupEffect
}