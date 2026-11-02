package com.buildsol.sakhicare.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.buildsol.sakhicare.presentation.screen.auth.AuthViewModel
import com.buildsol.sakhicare.presentation.screen.auth.ui.AuthRoot
import com.buildsol.sakhicare.presentation.screen.cycleLog.CycleSetupRoute
import com.buildsol.sakhicare.presentation.screen.dashboard.ui.DashboardRoute
import com.buildsol.sakhicare.presentation.screen.onboarding.OnboardingViewModel
import com.buildsol.sakhicare.presentation.screen.onboarding.ui.OnboardingRootScreen
import com.buildsol.sakhicare.presentation.screen.profile.ProfileScreen
import com.buildsol.sakhicare.presentation.screen.profile.ProfileViewModel
import com.buildsol.sakhicare.presentation.screen.splash.SplashViewModel
import com.buildsol.sakhicare.presentation.screen.splash.ui.SplashRoot


@Composable
fun SakhiCareNavigation(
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


            entry<AppDestination.Onboarding>{
                OnboardingRootScreen(
                    modifier = modifier,
                    viewModel = hiltViewModel<OnboardingViewModel>(),
                    onOnboardingCompleted = {  }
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

            entry<AppDestination.Profile> {
                ProfileScreen(
                    viewModel =  hiltViewModel<ProfileViewModel>()
                )
            }

            entry<AppDestination.Home>{
                DashboardRoute(
                    onNavigateToInsights = {},
                    onNavigateToLogPeriod = {backstack.add(AppDestination.CycleLog)},
                    onNavigateToEditCycle = {}
                )
            }

            entry<AppDestination.CycleLog> {
                CycleSetupRoute(
                    onNavigateHome = { backstack.add(AppDestination.Home) },
                    onNavigateBack = { backstack.add(AppDestination.Home) }
                )
            }
        },
    )
}