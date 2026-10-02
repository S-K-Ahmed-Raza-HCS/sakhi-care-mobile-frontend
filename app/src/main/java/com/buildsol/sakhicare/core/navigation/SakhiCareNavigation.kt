package com.buildsol.sakhicare.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.buildsol.sakhicare.core.presentation.app.AppUiState
import com.buildsol.sakhicare.core.presentation.app.appViewModel
import com.buildsol.sakhicare.presentation.screen.auth.AuthViewModel
import com.buildsol.sakhicare.presentation.screen.auth.ui.AuthRoot
import com.buildsol.sakhicare.presentation.screen.onboarding.OnboardingViewModel
import com.buildsol.sakhicare.presentation.screen.onboarding.ui.OnboardingRootScreen
import com.buildsol.sakhicare.presentation.screen.padlog.PadLogViewModel
import com.buildsol.sakhicare.presentation.screen.padlog.ui.PadLogScreen
import com.buildsol.sakhicare.presentation.screen.privacy.PrivacyPolicyViewModel
import com.buildsol.sakhicare.presentation.screen.privacy.ui.PrivacyPolicyScreen
import com.buildsol.sakhicare.presentation.screen.splash.SplashViewModel
import com.buildsol.sakhicare.presentation.screen.splash.ui.SplashRoot
import com.buildsol.sakhicare.presentation.screen.waterlog.WaterLogViewModel
import com.buildsol.sakhicare.presentation.screen.waterlog.ui.WaterLogScreen

@Composable
fun SakhiCareNavigation(
    onSetUiState:(AppUiState)->Unit,
    modifier:Modifier = Modifier,
    backstack: NavBackStack<NavKey>
) {
    NavDisplay(
        backStack = backstack,
        entryProvider = entryProvider {
            entry<AppDestination.Splash> {
                SplashRoot(
                    viewModel = hiltViewModel<SplashViewModel>(),
                    onAuthenticated = { backstack.add(AppDestination.Onboarding) },
                    onUnauthenticated = { backstack.add(AppDestination.Authentication) },
                    onForceUpdate = {}
                )
            }
            entry<AppDestination.PrivacyPolicy> {
                PrivacyPolicyScreen(
                    modifier = modifier,
                    viewModel = hiltViewModel<PrivacyPolicyViewModel>(),
                    onContinue = {backstack.add(AppDestination.Onboarding)}
                )
            }

            entry<AppDestination.Onboarding>{
                OnboardingRootScreen(
                    modifier = modifier,
                    viewModel = hiltViewModel<OnboardingViewModel>(),
                    onOnboardingCompleted = {  }
                )
            }

            entry<AppDestination.PadLog>{
                PadLogScreen(
                    modifier = modifier,
                    onSkip = { },
                    onNext = {  },
                    viewModel = appViewModel<PadLogViewModel>(
                        onSetAppUiState = onSetUiState
                    )
                )
            }

            entry<AppDestination.WaterLog>{
                WaterLogScreen(
                    modifier = modifier,
                    onSkip = { },
                    onNext = { },
                    viewModel = appViewModel<WaterLogViewModel>(
                        onSetAppUiState = onSetUiState
                    )
                )
            }


            entry< AppDestination.Authentication> {
                AuthRoot(
                    modifier = modifier,
                    viewModel = hiltViewModel<AuthViewModel>(),
                    onAuthenticated = {
                        backstack.add(AppDestination.PrivacyPolicy)
                    }
                )
            }
        },
    )
}