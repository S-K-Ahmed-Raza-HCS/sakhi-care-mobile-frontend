package com.sakhicare.app.presentation.screen.settings

import com.sakhicare.app.domain.model.UserProfile

data class SettingsUiState(
    // Only used for the header card (avatar, name, email)
    val profile: UserProfile? = null
)