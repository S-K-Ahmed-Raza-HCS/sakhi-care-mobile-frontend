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
import com.buildsol.sakhicare.core.presentation.snackbar.AppSnackBar
import com.buildsol.sakhicare.core.presentation.snackbar.AppSnackbarVisuals
import com.buildsol.sakhicare.di.SnackbarManagerEntryPoint
import dagger.hilt.android.EntryPointAccessors

@Composable
fun AppRoot() {
    val context = LocalContext.current

    val snackbarManager = remember {
        EntryPointAccessors.fromApplication(
            context.applicationContext,
            SnackbarManagerEntryPoint::class.java
        ).snackbarManager()
    }

    val snackbarHostState = remember { SnackbarHostState() }
    var appUiState by remember{ mutableStateOf( AppUiState()) }
    var dialog by remember { mutableStateOf<DialogUiState?>(null) }

    val backStack = rememberNavBackStack(
        AppDestination.WaterLog)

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
    LaunchedEffect(appUiState.dialog,appUiState.showDialog) {
        dialog = appUiState.dialog
    }

    if(appUiState.showDialog){
        dialog?.let { state ->
            AppDialog(
                state = state
            )
        }
    }

    Scaffold(
        snackbarHost = {
            AppSnackBar(state = snackbarHostState)
        }
    ) { padding ->
        SakhiCareNavigation(
            onSetUiState = {appUiState = it},
            modifier =  Modifier.padding(padding),
            backstack  = backStack
        )
    }
}