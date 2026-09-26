package com.buildsol.sakhicare

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.rememberNavBackStack
import com.buildsol.sakhicare.core.navigation.AppDestination
import com.buildsol.sakhicare.core.navigation.SakhiCareNavigation
import com.buildsol.sakhicare.core.notification.navigation.DeepLinkHandler
import com.buildsol.sakhicare.presentation.theme.SakhiCareTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.MutableSharedFlow
import javax.inject.Inject


@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var deepLinkHandler: DeepLinkHandler

    private val newIntentFlow = MutableSharedFlow<Intent>(
        extraBufferCapacity = 1
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {

            val backStack = rememberNavBackStack(
                AppDestination.Splash
            )

            // Initial intent
            LaunchedEffect(Unit) {
                deepLinkHandler.handle(intent)?.let { destination ->
                    backStack.add(destination)
                }
            }

            // New intents
            LaunchedEffect(Unit) {
                newIntentFlow.collect { intent ->
                    deepLinkHandler.handle(intent)?.let { destination ->
                        backStack.add(destination)
                    }
                }
            }

            SakhiCareTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize()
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

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)

        setIntent(intent)

        newIntentFlow.tryEmit(intent)
    }
}

