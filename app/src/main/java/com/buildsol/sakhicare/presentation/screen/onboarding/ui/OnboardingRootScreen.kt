package com.buildsol.sakhicare.presentation.screen.onboarding.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.buildsol.sakhicare.presentation.screen.onboarding.OnboardingEvent
import com.buildsol.sakhicare.presentation.screen.onboarding.OnboardingRoute
import com.buildsol.sakhicare.presentation.screen.onboarding.OnboardingViewModel

@Composable
fun OnboardingRootScreen(
    viewModel: OnboardingViewModel,
    onOnboardingCompleted: () -> Unit,
    modifier: Modifier = Modifier,
    onLinkClick: (String) -> Unit = {}
) {
    var route by remember {
        mutableStateOf<OnboardingRoute>(
            OnboardingRoute.WhatSakhiDoes
        )
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {

                OnboardingEvent.NavigateNext -> {
                    route = when (route) {
                        OnboardingRoute.WhatSakhiDoes ->
                            OnboardingRoute.PrivacyFirst

                        OnboardingRoute.PrivacyFirst ->
                            OnboardingRoute.WhatMatterMost

                        OnboardingRoute.WhatMatterMost ->
                            OnboardingRoute.HowWouldYouUseSakhi

                        // Usage selection is handled by ViewModel.
                        OnboardingRoute.HowWouldYouUseSakhi,
                        OnboardingRoute.FamilyMemberSelection,
                        OnboardingRoute.OrgCode -> route
                    }
                }

                OnboardingEvent.NavigateToLoggingForSelection -> {
                    route = OnboardingRoute.FamilyMemberSelection
                }

                OnboardingEvent.NavigateToOrgCodeEntry -> {
                    route = OnboardingRoute.OrgCode
                }

                OnboardingEvent.NavigateBack -> {
                    route = when (route) {
                        OnboardingRoute.WhatSakhiDoes ->
                            OnboardingRoute.WhatSakhiDoes

                        OnboardingRoute.PrivacyFirst ->
                            OnboardingRoute.WhatSakhiDoes

                        OnboardingRoute.WhatMatterMost ->
                            OnboardingRoute.PrivacyFirst

                        OnboardingRoute.HowWouldYouUseSakhi ->
                            OnboardingRoute.WhatMatterMost

                        OnboardingRoute.FamilyMemberSelection,
                        OnboardingRoute.OrgCode ->
                            OnboardingRoute.HowWouldYouUseSakhi
                    }
                }

                is OnboardingEvent.OnboardingCompleted -> {
                    onOnboardingCompleted()
                }
            }
        }
    }

    AnimatedContent(
        targetState = route,
        transitionSpec = {
            val goingForward =
                stepRank(targetState) >= stepRank(initialState)

            val enterOffset: (Int) -> Int = {
                if (goingForward) it else -it
            }

            val exitOffset: (Int) -> Int = {
                if (goingForward) -it else it
            }

            (
                    slideInVertically(
                        initialOffsetY = enterOffset
                    ) + fadeIn(tween(300))
                    ).togetherWith(
                    slideOutVertically(
                        targetOffsetY = exitOffset
                    ) + fadeOut(tween(300))
                ).using(
                    SizeTransform(clip = false) { _, _ ->
                        spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessMedium
                        )
                    }
                )
        },
        label = "onboarding_screen_transition",
        modifier = modifier.fillMaxSize()
    ) { targetRoute ->

        when (targetRoute) {

            OnboardingRoute.WhatSakhiDoes -> {
                WhatSakhiDoesScreen(
                    viewModel = viewModel
                )
            }

            OnboardingRoute.PrivacyFirst -> {
                PrivacyFirstScreen(
                    viewModel = viewModel,
                    onLinkClick = onLinkClick
                )
            }

            OnboardingRoute.WhatMatterMost -> {
                WhatMattersMostScreen(
                    viewModel = viewModel
                )
            }

            OnboardingRoute.HowWouldYouUseSakhi -> {
                HowWouldYouUseSakhiScreen(
                    viewModel = viewModel
                )
            }

            OnboardingRoute.FamilyMemberSelection -> {
                FamilyMemberSelectionScreen(
                    viewModel = viewModel
                )
            }

            OnboardingRoute.OrgCode -> {
                OrgCodeScreen(
                    viewModel = viewModel
                )
            }
        }
    }
}

private fun stepRank(route: OnboardingRoute): Int {
    return when (route) {
        OnboardingRoute.WhatSakhiDoes -> 1
        OnboardingRoute.PrivacyFirst -> 2
        OnboardingRoute.WhatMatterMost -> 3
        OnboardingRoute.HowWouldYouUseSakhi -> 4
        OnboardingRoute.FamilyMemberSelection -> 5
        OnboardingRoute.OrgCode -> 5
    }
}
