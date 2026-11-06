package com.buildsol.sakhicare.presentation.screen.settings

sealed interface SettingsEvent {
    data object NavigateBack : SettingsEvent
    data object NavigateToEditProfile : SettingsEvent
    data object NavigateToAddAccount : SettingsEvent
    data object NavigateToHelpSupport : SettingsEvent
    data object NavigateToPrivacy : SettingsEvent
    data object NavigateToTerms : SettingsEvent
}
 