package com.buildsol.sakhicare.core.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed interface AppDestination : NavKey {


    @Serializable
    data object Splash : AppDestination

    @Serializable
    data object Onboarding : AppDestination

    @Serializable
    data object Profile : AppDestination

    @Serializable
    data object Home : AppDestination

    @Serializable
    data object PrivacyPolicy : AppDestination

    @Serializable
    data object PadLog : AppDestination
    @Serializable
    data object WaterLog : AppDestination
    @Serializable
    data object WhatSakhiDoes: AppDestination
    @Serializable
    data object TrackingPreferences: AppDestination
    @Serializable
    data object FertileDayView : AppDestination
    @Serializable
    data object EstimateFertileWay : AppDestination
    @Serializable
    data object FertileWindowReadyView : AppDestination
    @Serializable
    data object ReminderOptIn : AppDestination

    @Serializable
    data object CrampLog : AppDestination

    @Serializable
    data object SymptomLog : AppDestination

    @Serializable
    data object CycleLog : AppDestination

    @Serializable
    data object Authentication : AppDestination
}

