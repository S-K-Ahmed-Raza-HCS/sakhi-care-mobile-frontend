package com.buildsol.sakhicare.presentation.screen.splash.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.buildsol.sakhicare.R
import com.buildsol.sakhicare.presentation.screen.splash.SplashStartupState
import com.buildsol.sakhicare.presentation.screen.splash.SplashViewModel
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun SplashRoot(
    viewModel: SplashViewModel,
    onAuthenticated: () -> Unit,
    onUnauthenticated: () -> Unit,
    onOnboarding : () -> Unit,
    onForceUpdate: () -> Unit
) {
    val uiState by viewModel.state.collectAsStateWithLifecycle()

    when (val startupState = uiState.startupState) {

        SplashStartupState.Loading -> {
            SplashScreen()
        }

        SplashStartupState.Continue -> {

            LaunchedEffect(uiState.isAuthenticated, uiState.isOnboardingCompleted) {
                if (!uiState.isOnboardingCompleted) {
                    onOnboarding()
                } else if (uiState.isAuthenticated) {
                    onAuthenticated()
                } else {
                    onUnauthenticated()
                }
            }
        }

        is SplashStartupState.Maintenance -> {
            MaintenanceScreen(
                message = startupState.message
            )
        }

        SplashStartupState.ForceUpdate -> {
            MaintenanceScreen(
                message = "Force Update"
            )
            //just one button that will take you to the apps update button
        }

        SplashStartupState.SoftUpdate ->{
            MaintenanceScreen(
                message = "Soft Update"
            )
            // the soft update screen should be called from here with the parameter of
            // one update button that will come from the nav graph
            // second one dismiss which basically class the authenticated(home) or unauthenticated(login)
        }

        is SplashStartupState.Error -> {
            MaintenanceScreen(
                message = "There is some error in the app"
            )
            // the error screen should be implemented
        }
    }
}

@Composable
fun SplashScreen () {
    val scheme = MaterialTheme.colorScheme

    val colors = listOf(
        Color(0xFFF9DCE4),
        Color(0xFFF3C9D4),
        Color(0xFFEDB4C2),
        Color(0xFFE79DAE),
        Color(0xFFE0879C)
    )

    var logoVisible by remember { mutableStateOf(false) }
    var titleVisible by remember { mutableStateOf(false) }
    var subtitleVisible by remember { mutableStateOf(false) }
    var flowersVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(150.milliseconds)
        flowersVisible = true
        delay(250.milliseconds)
        logoVisible = true
        delay(400.milliseconds)
        titleVisible = true
        delay(200.milliseconds)
        subtitleVisible = true
        delay(1800.milliseconds) // hold before navigating away
    }

    Box(modifier = Modifier.fillMaxSize()) {
        WavyBackground(colors = colors, modifier = Modifier.fillMaxSize())

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val width = maxWidth
            val height = maxHeight

            val flowerSpecs = remember {
                listOf(
                    FlowerSpec(0.08f, 0.10f, 46.dp, 0),
                    FlowerSpec(0.76f, 0.07f, 52.dp, 120),
                    FlowerSpec(0.05f, 0.46f, 42.dp, 240),
                    FlowerSpec(0.80f, 0.40f, 56.dp, 360),
                    FlowerSpec(0.10f, 0.72f, 46.dp, 480),
                    FlowerSpec(0.78f, 0.79f, 52.dp, 600)
                )
            }

            flowerSpecs.forEach { spec ->
                FloatingFlower(
                    visible = flowersVisible,
                    x = width * spec.xFraction,
                    y = height * spec.yFraction,
                    size = spec.size,
                    entranceDelay = spec.delayMs
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.Center)
                    .padding(horizontal = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                AnimatedVisibility(
                    visible = logoVisible,
                    enter = fadeIn(tween(700)) + scaleIn(
                        initialScale = 0.75f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessLow
                        )
                    )
                ) {
                    Image(
                        painter = painterResource(R.drawable.app_logo),
                        contentDescription = "Sakhi Care logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(220.dp)
                    )
                }

                AnimatedVisibility(
                    visible = titleVisible,
                    enter = fadeIn(tween(600)) + slideInVertically(
                        initialOffsetY = { it / 3 },
                        animationSpec = tween(600, easing = FastOutSlowInEasing)
                    )
                ) {
                    Text(
                        text = "Sakhi Care",
                        style = MaterialTheme.typography.displayLarge,
                        color = scheme.onPrimaryContainer
                    )
                }

                AnimatedVisibility(
                    visible = subtitleVisible,
                    enter = fadeIn(tween(600)) + slideInVertically(
                        initialOffsetY = { it / 4 },
                        animationSpec = tween(600, easing = FastOutSlowInEasing)
                    )
                ) {
                    Text(
                        text = "A friend who cares for you — every bloom, every day.",
                        textAlign = TextAlign.Center,
                        fontSize = 15.sp,
                        color = scheme.onPrimaryContainer.copy(alpha = 0.8f),
                        lineHeight = 20.sp
                    )
                }
            }
        }
    }
}

private data class FlowerSpec(
    val xFraction: Float,
    val yFraction: Float,
    val size: Dp,
    val delayMs: Int
)

@Composable
private fun FloatingFlower(
    visible: Boolean,
    x: Dp,
    y: Dp,
    size: Dp,
    entranceDelay: Int
) {
    var show by remember { mutableStateOf(false) }
    LaunchedEffect(visible) {
        if (visible) {
            delay(entranceDelay.toLong().milliseconds)
            show = true
        }
    }

    AnimatedVisibility(
        visible = show,
        modifier = Modifier.offset(x = x - size / 2, y = y - size / 2),
        enter = fadeIn(tween(500)) + scaleIn(
            initialScale = 0.3f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium
            )
        )
    ) {
        val infiniteTransition = rememberInfiniteTransition(label = "flowerFloat")
        val floatOffset by infiniteTransition.animateFloat(
            initialValue = -6f,
            targetValue = 6f,
            animationSpec = infiniteRepeatable(
                animation = tween(2200 + entranceDelay, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "floatY"
        )
        val rotation by infiniteTransition.animateFloat(
            initialValue = -6f,
            targetValue = 6f,
            animationSpec = infiniteRepeatable(
                animation = tween(2600 + entranceDelay, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "rotate"
        )

        Image(
            painter = painterResource(R.drawable.sakhi_care_flower),
            contentDescription = null,
            modifier = Modifier
                .size(size)
                .graphicsLayer {
                    translationY = floatOffset
                    rotationZ = rotation
                }
        )
    }
}
