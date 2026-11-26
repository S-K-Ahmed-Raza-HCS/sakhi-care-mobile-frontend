package com.buildsol.sakhicare.presentation.screen.profile

sealed interface ProfileEvent {
    data object NavigateBack : ProfileEvent

    data object NavigateToSignIn : ProfileEvent
    data class ShowMessage(val message: String) : ProfileEvent
}
 