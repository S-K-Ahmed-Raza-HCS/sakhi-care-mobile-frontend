package com.buildsol.sakhicare.presentation.screen.symptomlog.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.buildsol.sakhicare.presentation.component.OnboardingCard
import java.time.LocalDate

/**
 * First page – date selection.
 * Mirrors the design in D - 1.png.
 */
@Composable
fun DateSelectPage(
    selectedDate: LocalDate?,
    onDateSelected: (LocalDate) -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    OnboardingCard(
        modifier = modifier,
        title = "Select Date",
        description = "Choose the date for your symptom entry.",
        count = selectedDate?.dayOfMonth ?: 1,
        accentColor = MaterialTheme.colorScheme.primary,
        onIncrement = { onDateSelected(LocalDate.now()) },
        onDecrement = {},
        onNext = onNext,
        onSkip = {},
        canIncrement = false,
        canDecrement = false,
        icon = {
            // Placeholder for the date icon – replace with actual vector if needed.
            Box(
                modifier = Modifier.size(80.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("📅")
            }
        }
    )
}
