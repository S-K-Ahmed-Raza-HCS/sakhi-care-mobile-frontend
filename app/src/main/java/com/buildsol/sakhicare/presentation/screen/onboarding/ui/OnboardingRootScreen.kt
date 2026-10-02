package com.buildsol.sakhicare.presentation.screen.onboarding.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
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
import com.buildsol.sakhicare.presentation.screen.onboarding.UsageOption

@Composable
fun OnboardingRootScreen(
    viewModel: OnboardingViewModel,
    onOnboardingCompleted: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var route by remember {
        mutableStateOf<OnboardingRoute>(
            OnboardingRoute.WhatSakhiDoes
        )
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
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

                        OnboardingRoute.HowWouldYouUseSakhi ->
                            when (uiState.selectedUsageOption) {

                                UsageOption.Myself ->
                                    OnboardingRoute.Details

                                UsageOption.FamilyMember ->
                                    OnboardingRoute.FamilyMemberSelection

                                UsageOption.OrgCode ->
                                    OnboardingRoute.OrgCode

                                null -> route
                            }

                        OnboardingRoute.FamilyMemberSelection ->
                            OnboardingRoute.Details

                        OnboardingRoute.OrgCode ->
                            OnboardingRoute.Details

                        OnboardingRoute.Details ->
                            route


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

                        OnboardingRoute.PrivacyFirst ->
                            OnboardingRoute.WhatSakhiDoes

                        OnboardingRoute.HowWouldYouUseSakhi ->
                            OnboardingRoute.WhatMatterMost

                        OnboardingRoute.FamilyMemberSelection ->
                            OnboardingRoute.HowWouldYouUseSakhi

                        OnboardingRoute.OrgCode ->
                            OnboardingRoute.HowWouldYouUseSakhi

                        OnboardingRoute.Details ->
                            when (uiState.selectedUsageOption) {
                                UsageOption.FamilyMember ->
                                    OnboardingRoute.FamilyMemberSelection

                                UsageOption.OrgCode ->
                                    OnboardingRoute.OrgCode

                                else ->
                                    OnboardingRoute.HowWouldYouUseSakhi
                            }

                        OnboardingRoute.WhatSakhiDoes ->
                            route
                        OnboardingRoute.WhatMatterMost ->
                            OnboardingRoute.PrivacyFirst
                    }
                }

                OnboardingEvent.OnboardingCompleted -> {
                    onOnboardingCompleted()
                }

            }
        }
    }

    AnimatedContent(
        targetState = route,
        transitionSpec = {
            // Directional slide: forward (Continue) pushes the next screen up from below,
            // backward (Back) pulls the previous screen down into view.
            val goingForward = stepRank(targetState) >= stepRank(initialState)
            val enterOffset: (Int) -> Int = { if (goingForward) it else -it }
            val exitOffset: (Int) -> Int = { if (goingForward) -it else it }

            (slideInVertically(initialOffsetY = enterOffset) + fadeIn(tween(300)))
                .togetherWith(
                    slideOutVertically(targetOffsetY = exitOffset) + fadeOut(tween(300))
                )
                .using(SizeTransform(clip = false) { _, _ -> spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMedium) })
        },
        label = "onboarding_screen_transition",
        modifier = modifier
            .fillMaxSize()


    ) { targetRoute ->

        when (targetRoute) {

            OnboardingRoute.WhatSakhiDoes -> {
                WhatSakhiDoesScreen(viewModel = viewModel)
            }

            OnboardingRoute.PrivacyFirst -> {
                PrivacyFirstScreen(viewModel = viewModel)
            }

            OnboardingRoute.HowWouldYouUseSakhi -> {
                HowWouldYouUseSakhiScreen(viewModel = viewModel)
            }

            OnboardingRoute.FamilyMemberSelection -> {
                FamilyMemberSelectionScreen(
                    viewModel = viewModel,
                )
            }

            OnboardingRoute.OrgCode -> {
                OrgCodeScreen(
                    viewModel = viewModel,
                )
            }

            OnboardingRoute.Details -> {
                DetailsScreen(
                    viewModel = viewModel,
                )
            }

            OnboardingRoute.WhatMatterMost -> {
                WhatMattersMostScreen(
                    viewModel = viewModel,
                )
            }
        }
    }
}

private fun stepRank(route: OnboardingRoute): Int = when (route) {
    OnboardingRoute.WhatSakhiDoes -> 1
    OnboardingRoute.PrivacyFirst -> 2
    OnboardingRoute.WhatMatterMost -> 3
    OnboardingRoute.HowWouldYouUseSakhi -> 4
    OnboardingRoute.Details -> 5
    OnboardingRoute.FamilyMemberSelection -> 5
    OnboardingRoute.OrgCode -> 5
}