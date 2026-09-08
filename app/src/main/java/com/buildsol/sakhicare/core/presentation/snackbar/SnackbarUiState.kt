package com.buildsol.sakhicare.core.presentation.snackbar

import androidx.compose.material3.SnackbarDuration

data class SnackbarUiState(
    val message: String,
    val actionLabel: String? = null,
    val duration: SnackbarDuration = SnackbarDuration.Short,
    val isError: Boolean = false,
    val withDismissAction: Boolean = false
)