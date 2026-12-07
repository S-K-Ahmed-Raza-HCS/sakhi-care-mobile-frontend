package com.buildsol.sakhicare.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.buildsol.sakhicare.presentation.component.HtmlWebView
import com.buildsol.sakhicare.presentation.screen.auth.AuthViewModel
import com.buildsol.sakhicare.presentation.screen.auth.forgot.ForgotPasswordRoot
import com.buildsol.sakhicare.presentation.screen.auth.ui.AuthRoot
import com.buildsol.sakhicare.presentation.screen.cycleLog.CycleSetupRoute
import com.buildsol.sakhicare.presentation.screen.dashboard.ui.DashboardRoute
import com.buildsol.sakhicare.presentation.screen.dashboard.ui.FertileWindowDetailScreen
import com.buildsol.sakhicare.presentation.screen.helpAndSuggestion.ui.HelpSupportRoute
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
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        entryProvider = entryProvider {
            entry<AppDestination.Splash> {
                SplashRoot(
                    viewModel = hiltViewModel<SplashViewModel>(),
                    onAuthenticated = { backstack.add(AppDestination.Home) },
                    onUnauthenticated = { backstack.add(AppDestination.Authentication()) },
                    onForceUpdate = {},
                    onOnboarding = { backstack.add(AppDestination.Onboarding) }
                )
            }


            entry<AppDestination.Onboarding>{
                OnboardingRootScreen(
                    modifier = modifier,
                    viewModel = hiltViewModel<OnboardingViewModel>(),
                    onOnboardingCompleted = {
                        backstack.removeAll {
                            it is AppDestination.Onboarding
                        }
                        backstack.add(AppDestination.Authentication())
                    },
                    onLinkClick = { backstack.add(AppDestination.OpenLink(it)) }
                )
            }




            entry< AppDestination.Authentication> {dest ->
                AuthRoot(
                    modifier = modifier,
                    viewModel = hiltViewModel<AuthViewModel>(),
                    onNavigateBack = { backstack.removeAll{
                        it is AppDestination.Authentication
                    } },
                    onNavigateToHome = { backstack.add(AppDestination.Home) },
                    onNavigateToForgotPassword = {backstack.add(AppDestination.ForgotPassword)},
                    onNavigateToTerms = {backstack.add(AppDestination.TermsAndConditions)}
                )
            }



            entry<AppDestination.Profile> {
                ProfileScreen(
                    viewModel = hiltViewModel<ProfileViewModel>(),
                    onNavigateBack = {backstack.removeLastOrNull()},
                    onNavigateToFirstScreen = {
                        backstack.clear()
                        backstack.add(AppDestination.Authentication())
                    }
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
                    viewModel = hiltViewModel(),
                    onNavigateHome = {
                        backstack.removeLastOrNull()
                        backstack.add(AppDestination.Home)
                    },
                    onNavigateBack = {
                        backstack.removeLastOrNull()
                        backstack.add(AppDestination.Home)
                    }
                )
            }

            entry<AppDestination.Settings> {
                SettingsScreen(
                    viewModel = hiltViewModel(),
                    onNavigateBack = { backstack.removeLastOrNull() },
                    onNavigateToEditProfile = {backstack.add(AppDestination.Profile)},
                    onNavigateToAddAccount = {},
                    onNavigateToHelpSupport = {backstack.add(AppDestination.HelpSupportKey)},
                    onNavigateToPrivacy = {backstack.add(AppDestination.PrivacyPolicy)},
                    onNavigateToTerms = { backstack.add(AppDestination.TermsAndConditions) },
                )

            }

            entry<AppDestination.ForgotPassword> {
                ForgotPasswordRoot(
                    viewModel = hiltViewModel(),
                    onNavigateBack = { backstack.removeLastOrNull()
                    backstack.add(AppDestination.Authentication())}
                )
            }

            entry<AppDestination.FertileWindowDetail> {
                FertileWindowDetailScreen(
                    onClose = { backstack.removeLastOrNull() }
                )
            }

            entry<AppDestination.TermsAndConditions> {
                HtmlWebView(
                    modifier = modifier,
                    content = "https://apis.sakhicare.healcancersupport.com/terms"
                )
            }

            entry<AppDestination.PrivacyPolicy> {
                HtmlWebView(
                    modifier = modifier,
                    content = "https://apis.sakhicare.healcancersupport.com/privacy"
                )
            }

            entry<AppDestination.OpenLink> {dest ->
                HtmlWebView(
                    modifier = modifier,
                    content = dest.link ?: ""
                )
            }

            entry<AppDestination.HelpSupportKey> {
                HelpSupportRoute(
                    modifier = Modifier,
                    onBackClick = {
                        backstack.removeLastOrNull()
                    }
                )
            }
        },
    )
}