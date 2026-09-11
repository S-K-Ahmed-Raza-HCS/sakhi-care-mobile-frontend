package com.buildsol.sakhicare.presentation.screen.whatDoesSakhiDoes.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.buildsol.sakhicare.R
import com.buildsol.sakhicare.presentation.component.OnboardingScreenLayout
import com.buildsol.sakhicare.presentation.screen.whatDoesSakhiDoes.WhatSakhiDoesUiState
import com.buildsol.sakhicare.presentation.screen.whatDoesSakhiDoes.WhatSakhiDoesViewModel
import com.buildsol.sakhicare.presentation.theme.SurfaceVariant
import com.buildsol.sakhicare.presentation.theme.TextSecondary


@Composable
fun WhatSakhiDoes(
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: WhatSakhiDoesViewModel,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    OnboardingScreenLayout(
        currentStep = uiState.currentStep,
        totalSteps = uiState.totalSteps,
        onBackClick = null, // No back button on this step
        onContinueClick = onContinue
    ) {
        WhatSakhiDoesContent(
            uiState = uiState,
            onFeatureClicked = viewModel::onClick,
            modifier = modifier,
            onContinueClick = onContinue
        )
    }
}

@Composable
private fun WhatSakhiDoesContent(
    uiState: WhatSakhiDoesUiState,
    onContinueClick: () -> Unit,
    onFeatureClicked:(Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 16.dp),
    ) {
        OnboardingStepHeader(
            currentStep = uiState.currentStep,
            totalSteps = uiState.totalSteps,
            onBackClick = null,
        )

        Spacer(Modifier.height(32.dp))

        LogoBadge(modifier = Modifier.align(Alignment.CenterHorizontally))

        Spacer(Modifier.height(20.dp))

        Text(
            text = "What Sakhi does",
            style = MaterialTheme.typography.headlineSmall,
        )

        Spacer(Modifier.height(4.dp))

        Text(
            text = "Your personal space to stay on top of your cycle and wellness.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
        )

        Spacer(Modifier.height(24.dp))

        uiState.features.forEach { feature ->
            SelectionCard(
                icon = painterResource(id = feature.iconRes),
                title = feature.title,
                description = feature.description,
                selected = feature.id in uiState.selectedFeatureIds,
                onClick = {
                    onFeatureClicked(feature.id)
                },
            )
            Spacer(Modifier.height(12.dp))
        }

        Spacer(Modifier.weight(1f))

        DisclaimerBanner(text = "Sakhi does not diagnose or treat medical conditions.")

        Spacer(Modifier.height(16.dp))

        OnboardingContinueButton(onClick = onContinueClick, enabled = uiState.selectedFeatureIds.isNotEmpty())
    }
}

@Composable
fun LogoBadge(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(64.dp)
            .clip(CircleShape)
            .background(SurfaceVariant),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_sakhi_logo),
            contentDescription = null,
            modifier = Modifier.size(28.dp),
        )
    }
}

@Composable
fun DisclaimerBanner(text: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(SurfaceVariant)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Filled.Info,
            contentDescription = null,
            tint = TextSecondary,
            modifier = Modifier.size(16.dp),
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
        )
    }
}
