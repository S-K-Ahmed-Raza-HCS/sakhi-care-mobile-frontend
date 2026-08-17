package com.buildsol.sakhicare.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.buildsol.sakhicare.presentation.onboarding.OnboardingRoute
import com.buildsol.sakhicare.presentation.onboarding.OnboardingScreen
import com.buildsol.sakhicare.presentation.onboarding.OnboardingViewModel
import com.buildsol.sakhicare.presentation.screen.privacy.PrivacyPolicyViewModel
import com.buildsol.sakhicare.presentation.screen.privacy.ui.PrivacyPolicyScreen
import com.buildsol.sakhicare.presentation.screen.splash.SplashViewModel
import com.buildsol.sakhicare.presentation.screen.splash.ui.SplashScreen

@Composable
fun SakhiCareNavigation(
    modifier:Modifier = Modifier,
    backstack: NavBackStack<NavKey>
) {
    NavDisplay(
        backStack = backstack,
        modifier = modifier,
        entryProvider = entryProvider {
            entry<AppDestination.Splash> {
                SplashScreen(
                    viewModel = hiltViewModel<SplashViewModel>(),
                    onSplashFinished = {

                        backstack.add(AppDestination.PrivacyPolicy)
                    }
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
                OnboardingRoute(
                    modifier = modifier,
                    viewModel  = hiltViewModel<OnboardingViewModel>()
                ) { }
            }
        },
    )
}