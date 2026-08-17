package com.buildsol.sakhicare.presentation.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed interface AppDestination : NavKey {


    @Serializable
    data object Splash : AppDestination

    @Serializable
    data object Onboarding : AppDestination

    @Serializable
    data object Login : AppDestination

    @Serializable
    data object Home : AppDestination

    @Serializable
    data object PrivacyPolicy : AppDestination
}

