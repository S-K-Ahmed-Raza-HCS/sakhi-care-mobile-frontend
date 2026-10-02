package com.buildsol.sakhicare.presentation.screen.onboarding.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.buildsol.sakhicare.R
import com.buildsol.sakhicare.data.local.text.TextKey
import com.buildsol.sakhicare.presentation.component.SakhiButton
import com.buildsol.sakhicare.presentation.component.SakhiHtmlHeading
import com.buildsol.sakhicare.presentation.component.SakhiHtmlText
import com.buildsol.sakhicare.presentation.screen.onboarding.OnboardingAction
import com.buildsol.sakhicare.presentation.screen.onboarding.OnboardingUiState
import com.buildsol.sakhicare.presentation.screen.onboarding.OnboardingViewModel
import com.buildsol.sakhicare.presentation.screen.onboarding.component.SakhiFunctionalityRow
import com.buildsol.sakhicare.presentation.screen.onboarding.component.SakhiIconBox
import com.buildsol.sakhicare.presentation.screen.onboarding.component.SakhiOnboardingTopBar

private data class SakhiFeature(
    @param:DrawableRes val icon: Int,
    val title: String,
    val subtitle: String,
    val useAccent: Boolean = true,
)

@Composable
fun WhatSakhiDoesScreen(
    viewModel: OnboardingViewModel,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()



    WhatSakhiDoesContent(
        uiState = uiState,
        onAction = viewModel::onAction,
        modifier = modifier,
    )
}

@Composable
private fun WhatSakhiDoesContent(
    uiState: OnboardingUiState,
    onAction: (OnboardingAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val t = uiState.texts

    val features = remember(t) {
        listOf(
            SakhiFeature(
                R.drawable.ic_drop,
                t[TextKey.Onboarding.ABOUT_FEAT_TRACK].orEmpty(),
                t[TextKey.Onboarding.ABOUT_FEAT_TRACK_SUBTEXT].orEmpty(),
            ),
            SakhiFeature(
                R.drawable.ic_record,
                t[TextKey.Onboarding.ABOUT_FEAT_RECORD].orEmpty(),
                t[TextKey.Onboarding.ABOUT_FEAT_RECORD_SUBTEXT].orEmpty(),
                useAccent = false,
            ),
            SakhiFeature(
                R.drawable.ic_chart,
                t[TextKey.Onboarding.ABOUT_FEAT_PATTERN].orEmpty(),
                t[TextKey.Onboarding.ABOUT_FEAT_PATTERN_SUBTEXT].orEmpty(),
            ),
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 24.dp, vertical = 16.dp),
    ) {
        SakhiOnboardingTopBar(
            stepCount = uiState.currentStep.totalSteps,
            currentStep = uiState.currentStep.stepIndex,
            onBackClick = { onAction(OnboardingAction.OnBackClicked) },
        )

        Spacer(Modifier.height(24.dp))
        SakhiIconBox(icon = painterResource(R.drawable.ic_leaf))
        Spacer(Modifier.height(16.dp))
        SakhiHtmlHeading(html = t[TextKey.Onboarding.ABOUT_TITLE].orEmpty())
        Spacer(Modifier.height(4.dp))
        SakhiHtmlText(
            html = t[TextKey.Onboarding.ABOUT_SUBTITLE].orEmpty(),
            style = MaterialTheme.typography.bodyMedium,
        )

        Spacer(Modifier.height(24.dp))
        features.forEach { f ->
            SakhiFunctionalityRow(
                icon = painterResource(f.icon),
                title = f.title,
                subtitle = f.subtitle,
                iconTint = if (f.useAccent) MaterialTheme.colorScheme.primary
                else Color(0xFF6B7F70),
            )
        }

        Spacer(Modifier.fillMaxWidth().weight(1f))

        SakhiButton(
            text = "Continue",
            onClick = { onAction(OnboardingAction.OnContinueClicked) },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(8.dp))
        SakhiHtmlText(
            html = t[TextKey.Onboarding.ABOUT_DIAGNOSE_WARNING].orEmpty(),
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}