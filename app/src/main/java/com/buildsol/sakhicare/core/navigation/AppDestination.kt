package com.buildsol.sakhicare.core.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed interface AppDestination : NavKey {


    @Serializable
    data object Splash : AppDestination
    @Serializable
    data class OpenLink(val link: String?) : AppDestination

    @Serializable
    data object Onboarding : AppDestination

    @Serializable
    data object Profile : AppDestination

    @Serializable
    data object Home : AppDestination

    @Serializable
    data object Settings : AppDestination


    @Serializable
    data object PrivacyPolicy : AppDestination



    @Serializable
    data object CycleLog : AppDestination

    @Serializable
    data object TermsAndConditions : AppDestination


    @Serializable
    data class Authentication(
        val name:String? = null,
        val age:Int? = null,
        val phoneNumber:String? = null,
    ) : AppDestination
    @Serializable
    data object ForgotPassword : AppDestination

    @Serializable
    data object FertileWindowDetail : AppDestination
    @Serializable
    data object HelpSupportKey : AppDestination
}

