package com.buildsol.sakhicare.presentation.onboarding

import androidx.compose.foundation.layout.Box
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

@Composable
fun OnboardingRoute(
    modifier:Modifier,
    viewModel: OnboardingViewModel,
    onFinished: (OnboardingUiState) -> Unit = {},
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    OnboardingScreen(
        modifier = modifier,
        state = state,
        onEvent = { event ->
            if (event is OnboardingEvent.AllowNotifications ||
                event is OnboardingEvent.NotNowNotifications
            ) {
                viewModel.onEvent(event)

                if (state.currentPage == state.pages.lastIndex) {
                    onFinished(state)
                }
            } else {
                viewModel.onEvent(event)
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
            pagerState.animateScrollToPage(state.currentPage)
        }
    }

    LaunchedEffect(pagerState.currentPage) {
        if (pagerState.currentPage != state.currentPage) {
            // Pager swipes can be wired back to the ViewModel here if swipe navigation
            // is enabled for the product. Keeping state as the source of truth prevents
            // individual screens from owning navigation state.
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize(),
    ) {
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
        OnboardingTopBar(
            currentPage = state.currentPage,
            pageCount = state.pages.size,
            onBack = { onEvent(OnboardingEvent.Back) },
            onSkip = { onEvent(OnboardingEvent.Skip) },
            modifier = androidx.compose.ui.Modifier
                .fillMaxWidth()
                .then(androidx.compose.ui.Modifier.padding(horizontal = 24.dp, vertical = 18.dp)),
        )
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
