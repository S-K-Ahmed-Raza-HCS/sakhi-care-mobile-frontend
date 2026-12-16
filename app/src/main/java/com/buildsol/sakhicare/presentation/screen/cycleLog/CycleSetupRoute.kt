package com.buildsol.sakhicare.presentation.screen.cycleLog

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LocalFlorist
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.buildsol.sakhicare.R
import com.buildsol.sakhicare.presentation.component.SakhiButton
import com.buildsol.sakhicare.presentation.component.SakhiButtonVariant
import com.buildsol.sakhicare.presentation.component.SakhiDateField
import com.buildsol.sakhicare.presentation.component.SakhiIconButton
import com.buildsol.sakhicare.presentation.screen.onboarding.component.StaggeredEntrance
import com.buildsol.sakhicare.presentation.theme.IconSize

@Composable
fun CycleSetupRoute(
    onNavigateHome: () -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: CycleSetupViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.effects.collect { effect ->
            when (effect) {
                CycleSetupEffect.NavigateHome -> onNavigateHome()
                CycleSetupEffect.NavigateBack -> onNavigateBack()
            }
        }
    }

    CycleSetupScreen(state = state, onIntent = viewModel::onIntent)
}

@Composable
fun CycleSetupScreen(
    state: CycleSetupState,
    onIntent: (CycleSetupIntent) -> Unit,
) {
    BackHandler { onIntent(CycleSetupIntent.BackClicked) }

    Box(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
    ) {
        AnimatedContent(
            targetState = state.step,
            transitionSpec = { fadeIn(tween(300)) togetherWith fadeOut(tween(200)) },
            label = "cycleSetupStep",
        ) { step ->
            when (step) {
                CycleSetupStep.Form -> FormContent(state, onIntent)
                CycleSetupStep.FertileDays -> FertileDaysContent(onIntent)
                CycleSetupStep.Congratulations -> CongratulationsContent(onIntent)
            }
        }
    }
}

@Composable
private fun FormContent(state: CycleSetupState, onIntent: (CycleSetupIntent) -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 24.dp)
    ) {
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(Modifier.height(24.dp))
            Text(
                "Tell us about your cycle",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )
            Text(
                "This helps Sakhi personalize your predictions from day one.",
                style = MaterialTheme.typography.bodySmall,
            )
            Spacer(Modifier.height(20.dp))

//            Row(
//                Modifier
//                    .fillMaxWidth()
//                    .toggleable(
//                        value = state.isPregnant,
//                        role = Role.Checkbox,
//                        onValueChange = { onIntent(CycleSetupIntent.PregnantChanged(it)) },
//                    ),
//                verticalAlignment = Alignment.CenterVertically,
//            ) {
//                Switch(
//                    checked = state.isPregnant,
//                    onCheckedChange = null,
//                    colors = SwitchDefaults.colors(
//                        checkedThumbColor = Color(0xFFFFFFFF),
//                        checkedTrackColor = MaterialTheme.colorScheme.primary,
//                        checkedBorderColor = MaterialTheme.colorScheme.primary,
//
//                        uncheckedThumbColor = Color(0xFFFFD5DF),
//                        uncheckedTrackColor = Color(0xFFFFF1F0),
//                        uncheckedBorderColor = Color(0xFFE37795),
//
//                        disabledCheckedThumbColor = Color(0xFFFFFFFF),
//                        disabledCheckedTrackColor = Color(0xFFE84D78),
//                        disabledCheckedBorderColor = Color(0xFFE84D78),
//
//                        disabledUncheckedThumbColor = Color(0xFFFFD5DF),
//                        disabledUncheckedTrackColor = Color(0xFFFFF1F0),
//                        disabledUncheckedBorderColor = Color(0xFFE84D78)
//                    )
//                )
//                Spacer(Modifier.width(12.dp))
//                Text("Are you pregnant?", style = MaterialTheme.typography.bodySmall)
//            }
            Spacer(Modifier.height(16.dp))

            FormCard(title = "Last Period Start Date *") {
                SakhiDateField(
                    date = state.lastPeriodStart,
                    onDateSelected = { onIntent(CycleSetupIntent.LastPeriodSelected(it)) },
                )
            }
            Spacer(Modifier.height(16.dp))

            FormCard(title = "Average Cycle Length") {
                StepperRow(
                    valueText = "${state.cycleLength} Days",
                    canDecrement = state.cycleLength > CycleSetupLimits.CYCLE_MIN,
                    canIncrement = state.cycleLength < CycleSetupLimits.CYCLE_MAX,
                    onDecrement = { onIntent(CycleSetupIntent.CycleLengthChanged(-1)) },
                    onIncrement = { onIntent(CycleSetupIntent.CycleLengthChanged(+1)) },
                )
            }
            Spacer(Modifier.height(16.dp))

            FormCard(title = "Average Period Length") {
                StepperRow(
                    valueText = "${state.periodLength} Days",
                    canDecrement = state.periodLength > CycleSetupLimits.PERIOD_MIN,
                    canIncrement = state.periodLength < CycleSetupLimits.PERIOD_MAX,
                    onDecrement = { onIntent(CycleSetupIntent.PeriodLengthChanged(-1)) },
                    onIncrement = { onIntent(CycleSetupIntent.PeriodLengthChanged(+1)) },
                )
            }
        }

        SakhiButton(
            text = "Continue",
            onClick = { onIntent(CycleSetupIntent.ContinueClicked) },
            enabled = state.canContinue,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun FertileDaysContent(onIntent: (CycleSetupIntent) -> Unit) {
    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 16.dp)) {
        BackButton { onIntent(CycleSetupIntent.BackClicked) }

        Column(
            Modifier.weight(1f).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            StaggeredEntrance(key = CycleSetupStep.FertileDays, delayIndex = 0) {
                SetupBadge(Icons.Outlined.LocalFlorist)
            }
            Spacer(Modifier.height(16.dp))
            StaggeredEntrance(key = CycleSetupStep.FertileDays, delayIndex = 1) {
                Text(
                    "Show fertile days?",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(Modifier.height(8.dp))
            StaggeredEntrance(key = CycleSetupStep.FertileDays, delayIndex = 2) {
                Text(
                    "We'll estimate your fertile window based on your cycle data.",
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                )
            }
            Spacer(Modifier.height(24.dp))
            StaggeredEntrance(key = CycleSetupStep.FertileDays, delayIndex = 3) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    SakhiButton(
                        text = "Yes, Show it",
                        onClick = { onIntent(CycleSetupIntent.FertileDaysChosen(true)) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    SakhiButton(
                        text = "No, Skip for now.",
                        onClick = { onIntent(CycleSetupIntent.FertileDaysChosen(false)) },
                        variant = SakhiButtonVariant.Text,
                    )
                }
            }
        }
    }
}

@Composable
private fun CongratulationsContent(onIntent: (CycleSetupIntent) -> Unit) {
    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 16.dp)) {
        BackButton { onIntent(CycleSetupIntent.BackClicked) }

        Column(
            Modifier.weight(1f).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            StaggeredEntrance(key = CycleSetupStep.Congratulations, delayIndex = 0) {
                SetupBadge(Icons.Outlined.Spa)
            }
            Spacer(Modifier.height(16.dp))
            StaggeredEntrance(key = CycleSetupStep.Congratulations, delayIndex = 1) {
                Text(
                    "YOU TOLD US THE NEWS",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Spacer(Modifier.height(8.dp))
            StaggeredEntrance(key = CycleSetupStep.Congratulations, delayIndex = 2) {
                Text(
                    "Congratulations,\nSakhi",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
            }
            Spacer(Modifier.height(8.dp))
            StaggeredEntrance(key = CycleSetupStep.Congratulations, delayIndex = 3) {
                Text(
                    "However you're feeling right now, that's okay. Sakhi is here with you, at whatever pace feels right.",
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                )
            }
            Spacer(Modifier.height(16.dp))
            StaggeredEntrance(key = CycleSetupStep.Congratulations, delayIndex = 4) {
                SakhiButton(
                    text = "Return to Home →",
                    onClick = { onIntent(CycleSetupIntent.ReturnHomeClicked) },
                    variant = SakhiButtonVariant.Text,
                )
            }
        }
    }
}

@Composable
private fun BackButton(onClick: () -> Unit) {
    SakhiIconButton(
        painter = painterResource(R.drawable.ic_back),
        contentDescription = "Back",
        onClick = onClick,
        modifier = Modifier.size(IconSize.small),
    )
}

@Composable
private fun SetupBadge(icon: ImageVector) {
    val scheme = MaterialTheme.colorScheme
    Box(
        Modifier
            .size(48.dp)
            .clip(MaterialTheme.shapes.medium)
            .background(scheme.primaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = scheme.primary, modifier = Modifier.size(24.dp))
    }
}

@Composable
private fun FormCard(title: String, content: @Composable () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(Color(0xFFFBF1EE))
            .padding(16.dp)
    ) {
        Text(title, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        content()
    }
}

@Composable
private fun StepperRow(
    valueText: String,
    canDecrement: Boolean,
    canIncrement: Boolean,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            valueText,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            modifier = Modifier
                .weight(1f)
                .clip(MaterialTheme.shapes.small)
                .background(Color.White)
                .padding(horizontal = 12.dp, vertical = 10.dp),
        )
        Spacer(Modifier.width(8.dp))
//        StepperButton(Icons.Default.Remove, "Decrease", canDecrement, onDecrement)
//        StepperButton(Icons.Default.Add, "Increase", canIncrement, onIncrement)
    }
}

@Composable
private fun StepperButton(icon: ImageVector, description: String, enabled: Boolean, onClick: () -> Unit) {
    IconButton(onClick = onClick, enabled = enabled) {
        Icon(icon, contentDescription = description, modifier = Modifier.size(20.dp))
    }
}