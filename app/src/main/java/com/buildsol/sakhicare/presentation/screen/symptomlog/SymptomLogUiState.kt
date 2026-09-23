package com.buildsol.sakhicare.presentation.screen.symptomlog

import androidx.annotation.DrawableRes
import com.buildsol.sakhicare.R

sealed interface TimingOption {
    data object BeforePeriod : TimingOption
    data object DuringPeriod : TimingOption
    data object AfterPeriod : TimingOption
    data object AtDifferentTimes : TimingOption
    data object NotSureYet : TimingOption
}

data class TimingOptionUi(
    val option: TimingOption,
    @param:DrawableRes val iconRes: Int,
    val label: String
)

val timingOptions = listOf(
    TimingOptionUi(TimingOption.BeforePeriod, R.drawable.ic_timing_before_period, "Before my period"),
    TimingOptionUi(TimingOption.DuringPeriod, R.drawable.ic_timing_during_period, "During my period"),
    TimingOptionUi(TimingOption.AfterPeriod, R.drawable.ic_timing_after_period, "After my period"),
    TimingOptionUi(TimingOption.AtDifferentTimes, R.drawable.ic_timing_different_times, "At different times"),
    TimingOptionUi(TimingOption.NotSureYet, R.drawable.ic_timing_not_sure, "I'm not sure yet")
)

sealed interface DizzinessFeelingOption {
    data object Spinning : DizzinessFeelingOption
    data object LightHeaded : DizzinessFeelingOption
    data object Unsteady : DizzinessFeelingOption
    data object WeakFaint : DizzinessFeelingOption
    data object HardToDescribe : DizzinessFeelingOption
}

data class DizzinessFeelingUi(
    val option: DizzinessFeelingOption,
    @param:DrawableRes val iconRes: Int,
    val label: String
)

val dizzinessFeelingOptions = listOf(
    DizzinessFeelingUi(DizzinessFeelingOption.Spinning, R.drawable.ic_dizziness_spinning, "Spinning"),
    DizzinessFeelingUi(DizzinessFeelingOption.LightHeaded, R.drawable.ic_dizziness_light_headed, "Light-headed"),
    DizzinessFeelingUi(DizzinessFeelingOption.Unsteady, R.drawable.ic_dizziness_unsteady, "Unsteady"),
    DizzinessFeelingUi(DizzinessFeelingOption.WeakFaint, R.drawable.ic_dizziness_weak_faint, "Weak / Faint"),
    DizzinessFeelingUi(DizzinessFeelingOption.HardToDescribe, R.drawable.ic_dizziness_hard_to_describe, "Hard to describe")
)

sealed interface FrequencyOption {
    data object Rarely : FrequencyOption
    data object OnceInAWhile : FrequencyOption
    data object AFewTimesAWeek : FrequencyOption
    data object AlmostDaily : FrequencyOption
    data object ManyTimesADay : FrequencyOption
}

sealed interface DurationOption {
    data object AFewMoments : DurationOption
    data object SeveralMinutes : DurationOption
    data object AnHourOrMore : DurationOption
    data object ItVaries : DurationOption
}

sealed interface ImpactOption {
    data object WalkingAround : ImpactOption
    data object Sleep : ImpactOption
    data object WorkStudy : ImpactOption
    data object NothingMuch : ImpactOption
    data object Exercise : ImpactOption
    data object NotSure : ImpactOption
    data object TravellingCommuting : ImpactOption
    data object Concentrating : ImpactOption
}

data class ImpactOptionUi(
    val option: ImpactOption,
    @param:DrawableRes val iconRes: Int,
    val label: String
)

val impactOptions = listOf(
    ImpactOptionUi(ImpactOption.WalkingAround, R.drawable.ic_impact_walking, "Walking around"),
    ImpactOptionUi(ImpactOption.Sleep, R.drawable.ic_impact_sleep, "Sleep"),
    ImpactOptionUi(ImpactOption.WorkStudy, R.drawable.ic_impact_work_study, "Work / Study"),
    ImpactOptionUi(ImpactOption.NothingMuch, R.drawable.ic_impact_nothing_much, "Nothing much"),
    ImpactOptionUi(ImpactOption.Exercise, R.drawable.ic_impact_exercise, "Exercise"),
    ImpactOptionUi(ImpactOption.NotSure, R.drawable.ic_impact_not_sure, "Not sure"),
    ImpactOptionUi(ImpactOption.TravellingCommuting, R.drawable.ic_impact_travelling, "Travelling / Commuting"),
    ImpactOptionUi(ImpactOption.Concentrating, R.drawable.ic_impact_concentrating, "Concentrating")
)

sealed interface ContextOption {
    data object HadntHadMuchWater : ContextOption
    data object HadntEatenRecently : ContextOption
    data object WasFeelingTired : ContextOption
    data object HadBeenResting : ContextOption
    data object HadBeenActive : ContextOption
    data object WorkingStudying : ContextOption
    data object OnMyPeriod : ContextOption
    data object DontRemember : ContextOption
}

data class ContextOptionUi(
    val option: ContextOption,
    @param:DrawableRes val iconRes: Int,
    val label: String
)

val contextOptions = listOf(
    ContextOptionUi(ContextOption.HadntHadMuchWater, R.drawable.ic_context_water, "Hadn't had much water"),
    ContextOptionUi(ContextOption.HadntEatenRecently, R.drawable.ic_context_hasnt_eaten, "Hadn't eaten recently"),
    ContextOptionUi(ContextOption.WasFeelingTired, R.drawable.ic_context_tired, "Was feeling tired"),
    ContextOptionUi(ContextOption.HadBeenResting, R.drawable.ic_context_resting, "Had been resting"),
    ContextOptionUi(ContextOption.HadBeenActive, R.drawable.ic_context_active, "Had been active"),
    ContextOptionUi(ContextOption.WorkingStudying, R.drawable.ic_context_working, "Working / Studying"),
    ContextOptionUi(ContextOption.OnMyPeriod, R.drawable.ic_context_period, "On my period"),
    ContextOptionUi(ContextOption.DontRemember, R.drawable.ic_context_dont_remember, "Don't remember")
)

data class SymptomLogUiState(
    val currentPage: Int = 0,
    val dizzinessTiming: TimingOption? = null,
    val crampFeelings: Set<DizzinessFeelingOption> = emptySet(),
    val customCrampFeeling: String? = null,
    val frequency: FrequencyOption? = null,
    val duration: DurationOption? = null,
    val functionalImpacts: Set<ImpactOption> = emptySet(),
    val surroundingContext: Set<ContextOption> = emptySet(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
) {
    val isFirstPage: Boolean get() = currentPage == 0
    val isLastPage: Boolean get() = currentPage == PAGE_COUNT - 1
    companion object {
        const val PAGE_COUNT = 5
    }
}
