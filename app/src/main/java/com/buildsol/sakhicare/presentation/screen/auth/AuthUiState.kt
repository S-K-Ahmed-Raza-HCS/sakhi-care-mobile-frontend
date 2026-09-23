package com.buildsol.sakhicare.presentation.screen.auth

import com.buildsol.sakhicare.domain.model.User

data class AuthUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val isAuthenticated: Boolean = false,
    val user: User? = null
)