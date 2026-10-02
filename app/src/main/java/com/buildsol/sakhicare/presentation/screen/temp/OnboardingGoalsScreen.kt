package com.buildsol.sakhicare.presentation.screen.temp

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.SentimentSatisfied
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.buildsol.sakhicare.presentation.component.SakhiButton
import com.buildsol.sakhicare.presentation.component.SakhiText
import com.buildsol.sakhicare.presentation.screen.onboarding.component.SakhiOnboardingTopBar


enum class SakhiGoal {
    TrackPeriod,
    UnderstandMood,
    LogHealthMetrics,
    PrepareForDoctorVisit,
}

@Composable
@Preview
fun OnboardingGoalsScreen(
    onBackClick: () -> Unit = {},
    onContinueClick: (Set<SakhiGoal>) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var selectedGoals by remember { mutableStateOf<Set<SakhiGoal>>(emptySet()) }

    fun toggle(goal: SakhiGoal) {
        selectedGoals = if (goal in selectedGoals) {
            selectedGoals - goal
        } else {
            selectedGoals + goal
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp),
        ) {
            SakhiOnboardingTopBar(
                stepCount = 4,
                currentStep = 1,
                onBackClick = onBackClick,
                modifier = Modifier.padding(top = 12.dp),
            )

            SakhiText(
                text = buildAnnotatedString {
                    append("What matters ")
                    withStyle(SpanStyle(color = MaterialTheme.colorScheme.primary)) {
                        append("most")
                    }
                    append(" right now?")
                },
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(top = 24.dp),
            )

            SakhiText(
                text = "We'll build your home screen around this. You can add more later.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 6.dp),
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(top = 24.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SakhiOptionGridCard(
                        icon = Icons.Filled.WaterDrop,
                        iconTint = Color(0xFF3B82F6),
                        title = "Track my period",
                        selected = SakhiGoal.TrackPeriod in selectedGoals,
                        onClick = { toggle(SakhiGoal.TrackPeriod) },
                        modifier = Modifier.weight(1f),
                    )
                    SakhiOptionGridCard(
                        icon = Icons.Filled.SentimentSatisfied,
                        iconTint = Color(0xFFF59E0B),
                        title = "Understand my mood",
                        selected = SakhiGoal.UnderstandMood in selectedGoals,
                        onClick = { toggle(SakhiGoal.UnderstandMood) },
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SakhiOptionGridCard(
                        icon = Icons.Filled.Insights,
                        iconTint = Color(0xFF22C55E),
                        title = "Log health metrics",
                        selected = SakhiGoal.LogHealthMetrics in selectedGoals,
                        onClick = { toggle(SakhiGoal.LogHealthMetrics) },
                        modifier = Modifier.weight(1f),
                    )
                    SakhiOptionGridCard(
                        icon = Icons.Filled.Event,
                        iconTint = Color(0xFF3B82F6),
                        title = "Prepare for doctor visit",
                        selected = SakhiGoal.PrepareForDoctorVisit in selectedGoals,
                        onClick = { toggle(SakhiGoal.PrepareForDoctorVisit) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            SakhiButton(
                text = "Continue",
                onClick = { onContinueClick(selectedGoals) },
                modifier = Modifier.fillMaxWidth(),
            )

            SakhiText(
                text = "You can pick more than one goal anytime from settings.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
            )
        }
    }
}
