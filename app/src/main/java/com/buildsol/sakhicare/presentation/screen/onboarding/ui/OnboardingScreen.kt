package com.buildsol.sakhicare.presentation.screen.onboarding.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.buildsol.sakhicare.presentation.onboarding.OnboardingDimens
import com.buildsol.sakhicare.presentation.onboarding.OnboardingEvent
import com.buildsol.sakhicare.presentation.onboarding.OnboardingPage
import com.buildsol.sakhicare.presentation.onboarding.OnboardingUiState
import com.buildsol.sakhicare.presentation.onboarding.OnboardingViewModel

@Composable
fun OnboardingRoute(
    modifier: Modifier,
    viewModel: OnboardingViewModel,
    onFinished: (OnboardingUiState) -> Unit = {},
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    OnboardingScreen(
        modifier = modifier,
        state = state,
        onEvent = { event ->
            viewModel.onEvent(event)

            // NOTIFICATIONS is structurally always the last page produced by
            // pagesFor() (see OnboardingViewModel), so an Allow/Not-Now decision
            // always means onboarding is complete. We read viewModel.uiState.value
            // here (the fresh post-update state) rather than the `state` captured
            // by this lambda, which would otherwise be one step stale.
            val isNotificationDecision =
                event is OnboardingEvent.AllowNotifications ||
                        event is OnboardingEvent.NotNowNotifications

            if (isNotificationDecision) {
                onFinished(viewModel.uiState.value)
            }
        },
    )
}

@Composable
fun OnboardingScreen(
    modifier: Modifier,
    state: OnboardingUiState,
    onEvent: (OnboardingEvent) -> Unit,
) {
    val pagerState = rememberPagerState(
        initialPage = state.currentPage,
        pageCount = { state.pages.size },
    )

    LaunchedEffect(state.currentPage, state.pages) {
        if (pagerState.currentPage != state.currentPage) {
            pagerState.animateScrollToPage(
                page = state.currentPage,
                animationSpec = tween(
                    durationMillis = OnboardingDimens.PageTransitionDurationMs,
                    easing = FastOutSlowInEasing,
                ),
            )
        }
    }

    LaunchedEffect(pagerState.currentPage) {
        if (pagerState.currentPage != state.currentPage) {
            // Pager swipes can be wired back to the ViewModel here if swipe navigation
            // is enabled for the product. Keeping state as the source of truth prevents
            // individual screens from owning navigation state.
        }
    }

    Column(
        // Single source of truth for the onboarding background. Individual pages
        // (and DecorativeAccents) never paint their own background, so the color
        // stays consistent while swiping across the pager, and follows dark theme
        // automatically since it's read from MaterialTheme.colorScheme.
        modifier = modifier
            .fillMaxSize()
    ) {
        OnboardingTopBar(
            currentPage = state.currentPage,
            pageCount = state.pages.size,
            onBack = { onEvent(OnboardingEvent.Back) },
            onSkip = { onEvent(OnboardingEvent.Skip) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = OnboardingDimens.ScreenPaddingHorizontal,
                    vertical = OnboardingDimens.ScreenPaddingVertical - 4.dp,
                ),
        )
        HorizontalPager(
            state = pagerState,
            userScrollEnabled = false,
            modifier = Modifier.fillMaxSize(),
        ) { page ->
            OnboardingPageContent(
                page = state.pages[page],
                state = state,
                onEvent = onEvent,
            )
        }

        // Top navigation belongs outside individual page implementations so it remains
        // consistent throughout the dynamic flow.

    }
}

@Composable
private fun OnboardingPageContent(
    page: OnboardingPage,
    state: OnboardingUiState,
    onEvent: (OnboardingEvent) -> Unit,
) {
    when (page) {
        OnboardingPage.USAGE ->
            UsageScreen(state, onEvent)

        OnboardingPage.FAMILY_RELATIONSHIP ->
            FamilyRelationshipScreen(state, onEvent)

        OnboardingPage.ORGANIZATION_CODE ->
            OrganizationCodeScreen(state, onEvent)

        OnboardingPage.STARTING_POINT ->
            StartingPointScreen(state, onEvent)

        OnboardingPage.ALL_SET ->
            AllSetScreen(onEvent)

        OnboardingPage.NOTIFICATIONS ->
            NotificationScreen(state, onEvent)
    }
}