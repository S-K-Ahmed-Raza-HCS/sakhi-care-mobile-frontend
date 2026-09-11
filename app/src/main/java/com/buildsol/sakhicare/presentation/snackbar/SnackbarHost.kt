package com.buildsol.sakhicare.presentation.snackbar

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import com.buildsol.sakhicare.core.presentation.snackbar.AppSnackbarVisuals

@Composable
fun SnackbarHost(state: SnackbarHostState) {
    SnackbarHost(hostState = state) { data ->
        val visuals = data.visuals as? AppSnackbarVisuals
        val isError = visuals?.isError ?: false
        Snackbar(
            snackbarData = data,
            containerColor = if (isError) MaterialTheme.colorScheme.errorContainer
            else MaterialTheme.colorScheme.inverseSurface,
            contentColor = if (isError) MaterialTheme.colorScheme.onErrorContainer
            else MaterialTheme.colorScheme.inverseOnSurface,
            actionColor = if (isError) MaterialTheme.colorScheme.error
            else MaterialTheme.colorScheme.inversePrimary
        )
    }
}