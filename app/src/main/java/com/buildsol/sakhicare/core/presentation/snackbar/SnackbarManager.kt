package com.buildsol.sakhicare.core.presentation.snackbar

import androidx.compose.material3.SnackbarDuration
import jakarta.inject.Inject
import jakarta.inject.Singleton
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow

@Singleton
class SnackbarManager @Inject constructor() {

    private val _events = Channel<SnackbarUiState>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun show(
        message: String,
        actionLabel: String? = null,
        duration: SnackbarDuration = SnackbarDuration.Short,
        isError: Boolean = false,
        withDismissAction: Boolean = isError
    ) {
        _events.trySend(
            SnackbarUiState(message, actionLabel, duration, isError, withDismissAction)
        )
    }

    fun showError(message: String, actionLabel: String? = null) =
        show(message, actionLabel, duration = SnackbarDuration.Long, isError = true)
}