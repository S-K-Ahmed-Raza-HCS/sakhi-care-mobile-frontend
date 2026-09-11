package com.buildsol.sakhicare.presentation.screen.symptomlog.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.buildsol.sakhicare.presentation.component.LevelContainer
import com.buildsol.sakhicare.presentation.component.OnboardingCard
import com.buildsol.sakhicare.presentation.component.dropletPath

/**
 * Third page – flow intensity selection.
 * Mirrors the design in D 3.png.
 */
@Composable
fun FlowIntensityPage(
    intensity: Int,
    onIntensityChanged: (Int) -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    OnboardingCard(
        modifier = modifier,
        title = "Flow Intensity",
        description = "How intense was the symptom?",
        count = intensity,
        accentColor = MaterialTheme.colorScheme.primary,
        onIncrement = { onIntensityChanged((intensity + 1).coerceAtMost(10)) },
        onDecrement = { onIntensityChanged((intensity - 1).coerceAtLeast(1)) },
        onNext = onNext,
        onSkip = {},
        canIncrement = intensity < 10,
        canDecrement = intensity > 1,
        icon = {
            LevelContainer(
                modifier = Modifier.size(width = 150.dp, height = 250.dp),
                level = intensity,
                min = 1,
                max = 10,
                fillColorLight = MaterialTheme.colorScheme.secondary,
                fillColorDark = MaterialTheme.colorScheme.tertiary,
                waveHeightPx = 3f,
                emptyColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f),
                shapePath = ::dropletPath
            )
        }
    )
    // Additional UI below the card if needed – for example a slider.
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Intensity: $intensity", style = MaterialTheme.typography.titleMedium)
        Slider(
            value = intensity.toFloat(),
            onValueChange = { onIntensityChanged(it.toInt()) },
            valueRange = 1f..10f,
            steps = 8,
            modifier = Modifier.padding(horizontal = 24.dp)
        )
    }
}
