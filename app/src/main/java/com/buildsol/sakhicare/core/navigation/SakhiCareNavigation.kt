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
import com.buildsol.sakhicare.presentation.screen.onboarding.ui.OnboardingRoute
import com.buildsol.sakhicare.presentation.onboarding.OnboardingViewModel
import com.buildsol.sakhicare.presentation.screen.auth.AuthViewModel
import com.buildsol.sakhicare.presentation.screen.auth.ui.AuthRoot
import com.buildsol.sakhicare.presentation.screen.auth.ui.AuthScreen
import com.buildsol.sakhicare.presentation.screen.estimatedFertileDays.ui.EstimatedFertileDays
import com.buildsol.sakhicare.presentation.screen.estimatedFertileDays.EstimatedFertileDaysViewModel
import com.buildsol.sakhicare.presentation.screen.fertileDay.ui.FertileDayView
import com.buildsol.sakhicare.presentation.screen.fertileDay.FertileDayViewModel
import com.buildsol.sakhicare.presentation.screen.padlog.PadLogViewModel
import com.buildsol.sakhicare.presentation.screen.padlog.ui.PadLogScreen
import com.buildsol.sakhicare.presentation.screen.privacy.PrivacyPolicyViewModel
import com.buildsol.sakhicare.presentation.screen.privacy.ui.PrivacyPolicyScreen
import com.buildsol.sakhicare.presentation.screen.rememberOpt.ReminderOptInViewModel
import com.buildsol.sakhicare.presentation.screen.rememberOpt.ui.ReminderOptInScreen
import com.buildsol.sakhicare.presentation.screen.splash.SplashViewModel
import com.buildsol.sakhicare.presentation.screen.splash.ui.SplashScreen
import com.buildsol.sakhicare.presentation.screen.trackingPrefence.TrackingPreferencesViewModel
import com.buildsol.sakhicare.presentation.screen.trackingPrefence.ui.TrackingPreferencesScreen
import com.buildsol.sakhicare.presentation.screen.cramplog.CrampLogViewModel
import com.buildsol.sakhicare.presentation.screen.cramplog.ui.CrampLogScreen
import com.buildsol.sakhicare.presentation.screen.splash.ui.SplashRoot
import com.buildsol.sakhicare.presentation.screen.symptomlog.SymptomLogViewModel
import com.buildsol.sakhicare.presentation.screen.symptomlog.SymptomLogScreen
import com.buildsol.sakhicare.presentation.screen.waterlog.WaterLogViewModel
import com.buildsol.sakhicare.presentation.screen.waterlog.ui.WaterLogScreen
import com.buildsol.sakhicare.presentation.screen.whatDoesSakhiDoes.WhatSakhiDoesViewModel
import com.buildsol.sakhicare.presentation.screen.whatDoesSakhiDoes.ui.WhatSakhiDoes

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
                    onAuthenticated = { backstack.add(AppDestination.PrivacyPolicy) },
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
                OnboardingRoute(
                    modifier = modifier,
                    viewModel  = hiltViewModel<OnboardingViewModel>()
                ) { }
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

            entry<AppDestination.WhatSakhiDoes>{
                WhatSakhiDoes(
                    onContinue = {backstack.add(AppDestination.TrackingPreferences)},
                    modifier = modifier,
                    viewModel = appViewModel<WhatSakhiDoesViewModel> (
                        onSetAppUiState = onSetUiState
                    )
                )
            }

            entry<AppDestination.TrackingPreferences>{
                TrackingPreferencesScreen(
                    onContinue = {backstack.add(AppDestination.EstimateFertileWay)},
                    modifier = modifier,
                    onBack = {},
                    viewModel = appViewModel<TrackingPreferencesViewModel> (
                        onSetAppUiState = onSetUiState
                    )
                )
            }

            entry<AppDestination.FertileDayView>{
                FertileDayView(
                    onContinue = {backstack.add(AppDestination.ReminderOptIn)},
                    modifier = modifier,
                    onBackClick = {backstack.remove(AppDestination.FertileDayView)},
                    viewModel = appViewModel<FertileDayViewModel> (
                        onSetAppUiState = onSetUiState
                    )
                )
            }

            entry<AppDestination.EstimateFertileWay> {
                EstimatedFertileDays(
                    modifier = modifier,
                    viewModel = appViewModel<EstimatedFertileDaysViewModel> (
                        onSetAppUiState = onSetUiState
                    ),
                    onShowFertileView = {backstack.add(AppDestination.FertileDayView)},
                    onSkip = {backstack.add(AppDestination.ReminderOptIn)},
                    onBackClick = {}
                )
            }

            entry<AppDestination.ReminderOptIn> {
                ReminderOptInScreen(
                    modifier = modifier,
                    onBackClick = { backstack.remove(AppDestination.ReminderOptIn) },
                    onRemindersEnabled = { backstack.add(AppDestination.FertileDayView) },
                    onSkip = { },
                    viewModel = appViewModel<ReminderOptInViewModel> (
                        onSetAppUiState = onSetUiState
                    )
                )
            }

//            entry<AppDestination.CrampLog> {
//                CrampLogScreen(
//                    modifier = modifier,
//                    onBack = { backstack.remove(AppDestination.CrampLog) },
//                    viewModel = appViewModel<CrampLogViewModel>(
//                        onSetAppUiState = onSetUiState
//                    )
//                )
//            }

            entry<AppDestination.SymptomLog> {
                SymptomLogScreen(
                    modifier = modifier,
                    viewModel = appViewModel<SymptomLogViewModel>(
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