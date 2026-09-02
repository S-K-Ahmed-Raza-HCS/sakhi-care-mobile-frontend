package com.buildsol.sakhicare

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.rememberNavBackStack
import com.buildsol.sakhicare.core.navigation.AppDestination
import com.buildsol.sakhicare.core.navigation.SakhiCareNavigation
import com.buildsol.sakhicare.presentation.theme.SakhiCareTheme
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val backStack = rememberNavBackStack(
                AppDestination.FertileDayView)
            SakhiCareTheme {
                Scaffold(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background),
                ) { innerPadding ->
                    SakhiCareNavigation(
                        modifier = Modifier.padding(innerPadding),
                        backstack = backStack,
                        onSetUiState = {}
                    )
                }
            }
        }
    }
}

