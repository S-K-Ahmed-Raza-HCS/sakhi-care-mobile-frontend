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
import com.buildsol.sakhicare.presentation.screen.auth.ui.ForgotPasswordRoot
import com.buildsol.sakhicare.presentation.screen.cycleLog.CycleSetupRoute
import com.buildsol.sakhicare.presentation.screen.dashboard.ui.DashboardRoute
import com.buildsol.sakhicare.presentation.screen.onboarding.OnboardingViewModel
import com.buildsol.sakhicare.presentation.screen.onboarding.ui.OnboardingRootScreen
import com.buildsol.sakhicare.presentation.screen.profile.ProfileScreen
import com.buildsol.sakhicare.presentation.screen.profile.ProfileViewModel
import com.buildsol.sakhicare.presentation.screen.settings.SettingsScreen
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
                    onAuthenticated = { backstack.add(AppDestination.Authentication()) },
                    onUnauthenticated = { backstack.add(AppDestination.Onboarding) },
                    onForceUpdate = {}
                )
            }


            entry<AppDestination.Onboarding>{
                OnboardingRootScreen(
                    modifier = modifier,
                    viewModel = hiltViewModel<OnboardingViewModel>(),
                    onOnboardingCompleted = {name,age,phoneNumber ->
                        backstack.add(AppDestination.Authentication(
                            name = name,
                            age = age,
                            phoneNumber = phoneNumber
                        ))
                    }
                )
            }




            entry< AppDestination.Authentication> {dest ->
                AuthRoot(
                    modifier = modifier,
                    viewModel = hiltViewModel<AuthViewModel>(),
                    onNavigateBack = { backstack.removeLastOrNull() },
                    onNavigateToHome = { backstack.add(AppDestination.Home) },
                    onNavigateToForgotPassword = {backstack.add(AppDestination.ForgotPassword)},
                    onNavigateToTerms = {}
                )
            }

            entry<AppDestination.PadLog> {

            }

            entry<AppDestination.Profile> {
                ProfileScreen(
                    viewModel = hiltViewModel<ProfileViewModel>(),
                    onNavigateBack = {backstack.removeLastOrNull()},
                    onNavigateToFirstScreen = {}
                )
            }

            entry<AppDestination.Home>{
                DashboardRoute(
                    onNavigateToInsights = {},
                    onNavigateToLogPeriod = {backstack.add(AppDestination.CycleLog)},
                    onNavigateToEditCycle = {backstack.add(AppDestination.CycleLog)},
                    onNavigateToProfile = {backstack.add(AppDestination.Settings)}
                )
            }

            entry<AppDestination.CycleLog> {
                CycleSetupRoute(
                    onNavigateHome = { backstack.add(AppDestination.Home) },
                    onNavigateBack = { backstack.add(AppDestination.Home) }
                )
            }

            entry<AppDestination.Settings> {
                SettingsScreen(
                    viewModel = hiltViewModel(),
                    onNavigateBack = { backstack.removeLastOrNull() },
                    onNavigateToEditProfile = {backstack.add(AppDestination.Profile)},
                    onNavigateToAddAccount = {},
                    onNavigateToHelpSupport = {},
                    onNavigateToPrivacy = {},
                    onNavigateToTerms = {  },
                )

            }

            entry<AppDestination.ForgotPassword> {
                ForgotPasswordRoot(
                    viewModel = hiltViewModel(),
                    onNavigateBack = { backstack.removeLastOrNull()
                    backstack.add(AppDestination.Authentication())}
                )
            }
        },
    )
}