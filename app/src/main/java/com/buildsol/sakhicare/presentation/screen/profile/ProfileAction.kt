package com.buildsol.sakhicare.presentation.screen.profile

sealed interface ProfileAction {
    data object BackClicked : ProfileAction
    data class NameChanged(val value: String) : ProfileAction
    data class AgeChanged(val value: String) : ProfileAction
    data object SaveClicked : ProfileAction
    data object RetryClicked : ProfileAction
    data object LogoutClicked : ProfileAction
    data object DeleteAccountClicked : ProfileAction
}
 