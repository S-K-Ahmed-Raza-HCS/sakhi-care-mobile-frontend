package com.buildsol.sakhicare.core.presentation.app

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation3.runtime.rememberNavBackStack
import com.buildsol.sakhicare.core.navigation.AppDestination
import com.buildsol.sakhicare.core.navigation.SakhiCareNavigation
import com.buildsol.sakhicare.core.presentation.dialog.AppDialog
import com.buildsol.sakhicare.core.presentation.dialog.DialogUiState
import com.buildsol.sakhicare.core.presentation.snackbar.AppSnackbarVisuals
import com.buildsol.sakhicare.di.SnackbarManagerEntryPoint
import com.buildsol.sakhicare.presentation.snackbar.SnackbarHost
import dagger.hilt.android.EntryPointAccessors

/**
 * The root composable of the application.
 *
 * Sets up:
 * - [AppUiState] state management via ViewModel
 * - [SnackbarHost] for displaying snackbars throughout the app
 * - Dialog state management
 * - Navigation host via [SakhiCareNavigation]
 */
@Composable
fun AppRoot() {
    val context = LocalContext.current

    // Get the snackbar manager from Hilt DI
    val snackbarManager = remember {
        EntryPointAccessors.fromApplication(
            context.applicationContext,
            SnackbarManagerEntryPoint::class.java
        ).snackbarManager()
    }

    // UI state shared across the entire app
    var appUiState by remember { mutableStateOf(AppUiState()) }
    var dialog by remember { mutableStateOf<DialogUiState?>(null) }

    // Snackbar host state for displaying snackbars
    val snackbarHostState = remember { SnackbarHostState() }

    // Navigation back stack
    val backStack = rememberNavBackStack(AppDestination.WaterLog)

    // Collect snackbar events from ViewModel and display them
    LaunchedEffect(snackbarManager) {
        snackbarManager.events.collect { ui ->
            snackbarHostState.showSnackbar(
                AppSnackbarVisuals(
                    message = ui.message,
                    actionLabel = ui.actionLabel,
                    withDismissAction = ui.withDismissAction,
                    duration = ui.duration,
                    isError = ui.isError
                )
            )
        }
    }


    // Keep dialog state in sync with appUiState
    LaunchedEffect(appUiState.dialog, appUiState.showDialog) {
        dialog = appUiState.dialog
    }

    // Show dialog if needed
    if (appUiState.showDialog) {
        dialog?.let { state ->
            AppDialog(state = state)
        }
    }

    Scaffold(
        // Use our shared SnackbarHost instead of duplicating the snackbar logic
        snackbarHost = { SnackbarHost(state = snackbarHostState) }
    ) { padding ->
        SakhiCareNavigation(
            onSetUiState = { appUiState = it },
            modifier = Modifier.padding(padding),
            backstack = backStack
        )
    }
}