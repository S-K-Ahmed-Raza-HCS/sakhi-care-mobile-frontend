package com.buildsol.sakhicare.presentation.screen.symptomlog.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.buildsol.sakhicare.presentation.component.OnboardingCard

/**
 * Second page – symptom checklist.
 * Mirrors the design in D -4.png.
 */
@Composable
fun SymptomChecklistPage(
    selectedSymptoms: List<String>,
    onToggleSymptom: (String) -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    val symptomOptions = listOf("Cramps", "Back Pain", "Headache", "Nausea", "Bloating")

    OnboardingCard(
        modifier = modifier,
        title = "Symptoms",
        description = "Select the symptoms you experienced.",
        count = selectedSymptoms.size,
        accentColor = MaterialTheme.colorScheme.secondary,
        onIncrement = {},
        onDecrement = {},
        onNext = onNext,
        onSkip = {},
        canIncrement = false,
        canDecrement = false,
        icon = {
            // Placeholder icon.
            Box(
                modifier = Modifier.size(80.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("🔎")
            }
        }
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        symptomOptions.forEach { symptom ->
            FilterChip(
                selected = selectedSymptoms.contains(symptom),
                onClick = { onToggleSymptom(symptom) },
                label = { Text(symptom) },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
