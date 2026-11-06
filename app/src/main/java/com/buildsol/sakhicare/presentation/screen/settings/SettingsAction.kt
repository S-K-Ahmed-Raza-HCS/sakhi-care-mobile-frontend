package com.buildsol.sakhicare.presentation.screen.settings

sealed interface SettingsAction {
    data object Refresh : SettingsAction
    data object BackClicked : SettingsAction
    data object EditProfileClicked : SettingsAction
    data object AddAccountClicked : SettingsAction
    data object HelpSupportClicked : SettingsAction
    data object PrivacyClicked : SettingsAction
    data object TermsClicked : SettingsAction
}
 