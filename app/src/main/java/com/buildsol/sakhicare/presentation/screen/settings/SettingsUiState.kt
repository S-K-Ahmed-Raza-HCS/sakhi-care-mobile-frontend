package com.buildsol.sakhicare.presentation.screen.settings

import com.buildsol.sakhicare.domain.model.UserProfile

data class SettingsUiState(
    // Only used for the header card (avatar, name, email)
    val profile: UserProfile? = null
)