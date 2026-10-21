package com.buildsol.sakhicare.presentation.screen.profile

import com.buildsol.sakhicare.domain.model.UserProfile

data class ProfileUiState(
    val isLoading: Boolean = false,
    val profile: UserProfile? = null,
    val error: String? = null
)