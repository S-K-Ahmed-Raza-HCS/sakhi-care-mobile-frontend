package com.buildsol.sakhicare.presentation.screen.onboarding.ui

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
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.buildsol.sakhicare.R
import com.buildsol.sakhicare.data.local.text.TextKey
import com.buildsol.sakhicare.presentation.component.SakhiButton
import com.buildsol.sakhicare.presentation.component.SakhiHtmlHeading
import com.buildsol.sakhicare.presentation.component.SakhiHtmlText
import com.buildsol.sakhicare.presentation.component.SakhiText
import com.buildsol.sakhicare.presentation.screen.onboarding.OnboardingAction
import com.buildsol.sakhicare.presentation.screen.onboarding.OnboardingUiState
import com.buildsol.sakhicare.presentation.screen.onboarding.OnboardingViewModel
import com.buildsol.sakhicare.presentation.screen.onboarding.UsageOption
import com.buildsol.sakhicare.presentation.screen.onboarding.component.SakhiOptionCard
import com.buildsol.sakhicare.presentation.screen.onboarding.component.SakhiOnboardingTopBar

@Composable
fun HowWouldYouUseSakhiScreen(
    viewModel: OnboardingViewModel,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    HowWouldYouUseSakhiContent(uiState = uiState, onAction = viewModel::onAction, modifier = modifier)
}

@Composable
private fun HowWouldYouUseSakhiContent(
    uiState: OnboardingUiState,
    onAction: (OnboardingAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val t = uiState.texts
    val entranceKey = uiState.currentStep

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
        StaggeredEntrance(key = entranceKey, delayIndex = 0) {
            SakhiHtmlHeading(html = t[TextKey.Onboarding.SAKHI_USE_TITLE].orEmpty())
        }
        Spacer(Modifier.height(4.dp))
        StaggeredEntrance(key = entranceKey, delayIndex = 1) {
            SakhiHtmlText(
                html = t[TextKey.Onboarding.SAKHI_USE_SUBTITLE].orEmpty(),
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        Spacer(Modifier.height(24.dp))
        StaggeredEntrance(key = entranceKey, delayIndex = 2) {
            SakhiOptionCard(
                icon = painterResource(R.drawable.ic_myself),
                title = t[TextKey.Onboarding.SAKHI_USE_MYSELF_OPTION_TITLE].orEmpty(),
                subtitle = t[TextKey.Onboarding.SAKHI_USE_MYSELF_OPTION_SUBTEXT].orEmpty(),
                onClick = { onAction(OnboardingAction.OnUsageOptionSelected(UsageOption.Myself)) },
            )
        }
        Spacer(Modifier.height(16.dp))
        StaggeredEntrance(key = entranceKey, delayIndex = 3) {
            SakhiOptionCard(
                icon = painterResource(R.drawable.ic_family),
                title = t[TextKey.Onboarding.SAKHI_USE_FAMILY_MEMBER_OPTION_TITLE].orEmpty(),
                subtitle = t[TextKey.Onboarding.SAKHI_USE_FAMILY_MEMBER_OPTION_SUBTEXT].orEmpty(),
                onClick = { onAction(OnboardingAction.OnUsageOptionSelected(UsageOption.FamilyMember)) },
            )
        }
        Spacer(Modifier.height(16.dp))
        StaggeredEntrance(key = entranceKey, delayIndex = 4) {
            SakhiOptionCard(
                icon = painterResource(R.drawable.ic_org),
                title = t[TextKey.Onboarding.SAKHI_USE_ORG_CODE_OPTION_TITLE].orEmpty(),
                subtitle = t[TextKey.Onboarding.SAKHI_USE_ORG_CODE_OPTION_SUBTEXT].orEmpty(),
                onClick = { onAction(OnboardingAction.OnUsageOptionSelected(UsageOption.OrgCode)) },
            )
        }

        Spacer(Modifier.weight(1f))
        StaggeredEntrance(key = entranceKey, delayIndex = 5) {
            SakhiText(
                text = "You can add or switch profiles anytime from settings.",
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}