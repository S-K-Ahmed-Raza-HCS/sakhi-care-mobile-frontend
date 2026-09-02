package com.buildsol.sakhicare.presentation.screen.trackingPrefence.ui

import androidx.annotation.DrawableRes
import com.buildsol.sakhicare.R

data class TrackingOption(
    val id: String,
    @param:DrawableRes val iconRes: Int,
    val label: String,
    val selected: Boolean = false,
) {
    companion object {
        val defaultOptions = listOf(
            TrackingOption(id = "period_dates", iconRes = R.drawable.ic_period_dates, label = "Period dates"),
            TrackingOption(id = "flow", iconRes = R.drawable.ic_flow, label = "Flow"),
            TrackingOption(id = "cramps_pain", iconRes = R.drawable.ic_cramps, label = "Cramps & pain"),
            TrackingOption(id = "discharge", iconRes = R.drawable.ic_discharge, label = "Discharge / fluid"),
            TrackingOption(id = "mood_stress", iconRes = R.drawable.ic_mood_stress, label = "Mood & stress"),
            TrackingOption(
                id = "dizziness_other",
                iconRes = R.drawable.ic_dizziness,
                label = "Dizziness & other symptoms",
            ),
        )
    }
}