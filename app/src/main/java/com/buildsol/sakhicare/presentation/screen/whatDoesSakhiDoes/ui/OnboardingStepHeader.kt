package com.buildsol.sakhicare.presentation.screen.whatDoesSakhiDoes.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.buildsol.sakhicare.presentation.theme.TextSecondary

@Composable
fun OnboardingStepHeader(
    currentStep: Int,
    totalSteps: Int,
    onBackClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBackClick != null) {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                )
            }
        } else {
            // Empty spacer so the step label stays pinned to the right even
            // when there's no back button.
            Row {}
        }

        Text(
            text = "Step $currentStep / $totalSteps",
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary,
        )
    }
}
