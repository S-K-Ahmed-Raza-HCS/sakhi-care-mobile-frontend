package com.sakhicare.app.presentation.screen.dashboard.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sakhicare.app.core.presentation.dialog.AppDialog
import com.sakhicare.app.core.presentation.dialog.DialogUiState
import com.sakhicare.app.presentation.component.AnimateOnVisible
import com.sakhicare.app.presentation.component.DashboardHeader
import com.sakhicare.app.presentation.component.DashboardHeaderUi
import com.sakhicare.app.presentation.screen.dashboard.CycleDayType
import com.sakhicare.app.presentation.screen.dashboard.CycleStatusEffect
import com.sakhicare.app.presentation.screen.dashboard.CycleStatusIntent
import com.sakhicare.app.presentation.screen.dashboard.CycleStatusState
import com.sakhicare.app.presentation.screen.dashboard.WeekStrip
import com.sakhicare.app.presentation.screen.dashboard.viewmodel.CycleStatusViewModel
import com.sakhicare.app.presentation.screen.dashboard.viewmodel.CycleTrendsViewModel
import com.sakhicare.app.presentation.screen.dashboard.viewmodel.DashboardEffect
import com.sakhicare.app.presentation.screen.dashboard.viewmodel.DashboardIntent
import com.sakhicare.app.presentation.screen.dashboard.viewmodel.DashboardViewModel
import com.sakhicare.app.presentation.screen.dashboard.viewmodel.RecommendationViewModel
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun DashboardRoute(
    onNavigateToLogPeriod: () -> Unit,
    onNavigateToEditCycle: () -> Unit,
    onNavigateToInsights: () -> Unit,
    onNavigateToProfile: () -> Unit,
    dashboardViewModel: DashboardViewModel = hiltViewModel(),
    statusViewModel: CycleStatusViewModel = hiltViewModel(),
    trendsViewModel: CycleTrendsViewModel = hiltViewModel(),
    recommendationViewModel: RecommendationViewModel = hiltViewModel(),
) {
    val dash by dashboardViewModel.state.collectAsStateWithLifecycle()
    val statusState by statusViewModel.state.collectAsStateWithLifecycle()

    // Same fetch on first show and on return from Profile, so the header never shows a stale name/avatar.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { dashboardViewModel.refreshProfile() }

    // Without this, the lambdas captured on first composition can go stale
    val logCb by rememberUpdatedState(onNavigateToLogPeriod)
    val editCb by rememberUpdatedState(onNavigateToEditCycle)
    val profileCb by rememberUpdatedState(onNavigateToProfile)


    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(statusViewModel) {
        statusViewModel.effects.collect { effect ->
            when (effect) {
                CycleStatusEffect.NavigateToLogPeriod -> logCb()
                CycleStatusEffect.NavigateToEditCycle -> editCb()
                CycleStatusEffect.NavigateToFertileWindowDetail -> {}
            }
        }
    }

    LaunchedEffect(dashboardViewModel) {
        dashboardViewModel.effects.collect { effect ->
            when(effect){
                DashboardEffect.NavigateToProfile -> profileCb()
                DashboardEffect.SavedAsSpotting -> {
                    snackbar.showSnackbar("Logged as spotting. It's too soon after your last period.")
                }
            }

        }
    }

    // Gated on data, not on a flag we set ourselves: it disappears for good once she logs a period.
    // Dismissing only hides it for this visit, so setup can't be lost.
    var setupDismissed by rememberSaveable { mutableStateOf(false) }
    if (dash.showSetupPrompt && !setupDismissed) {
        LogDialog(
            avatar = dash.header.avatarUrl,
            name = dash.header.userName,
            contentDescription = "Avatar of ${dash.header.userName}",
            onContinue = {
                setupDismissed = true
                statusViewModel.navigateToLogPeriod()
            },
            circleSize = 88.dp,
            onDismissRequest = { setupDismissed = true }
        )
    }

    if (dash.periodPrompt != null) {
        PeriodPromptDialog(
            onNewPeriod = { dashboardViewModel.onIntent(DashboardIntent.ResolvePrompt(true)) },
            onSpotting = { dashboardViewModel.onIntent(DashboardIntent.ResolvePrompt(false)) },
            onDismiss = { dashboardViewModel.onIntent(DashboardIntent.DismissPrompt) },
        )
    }

    // One dialog at a time: the streak popup waits for the others.
    val streakDays = dash.celebrateStreakDays
    if (streakDays != null && dash.periodPrompt == null && !(dash.showSetupPrompt && !setupDismissed)) {
        StreakCompletedDialog(
            days = streakDays,
            onDismiss = { dashboardViewModel.onIntent(DashboardIntent.DismissStreakDialog) },
        )
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        snackbarHost = { SnackbarHost(snackbar) },
    ) { paddingValues ->

        DashboardScreen(
            modifier = Modifier.padding(paddingValues),
            header = dash.header,
            today = dash.today,
            loggedDays = dash.loggedDays,
            dayTypes = dash.dayTypes,
            statusState = statusState,
            onProfileClick = {dashboardViewModel.navigateToProfile()},
            onStatusIntent = statusViewModel::onIntent,
            showQuickQuestion = dash.showQuickQuestion,
            onQuickAnswer = { isPeriodToday ->
                dashboardViewModel.onIntent(DashboardIntent.QuickAnswer(isPeriodToday))
            },
            trends = {
                CycleTrendsRoute(
                    onNavigateToInsights = onNavigateToInsights,
                    modifier = Modifier.padding(horizontal = 16.dp),
                    viewModel = trendsViewModel,
                )
            },
            recommendations = {
                RecommendationSection(viewModel = recommendationViewModel)
            },
        )
//        BottomBarWrapper(
//            selectedTab = selectedTab,
//            onTabSelected = {  },
//            onFabClick = { logCb() },
//            modifier = Modifier.padding(paddingValues)
//        ){
//            DashboardScreen(
//                modifier = Modifier,
//                header = dash.header,
//                today = dash.today,
//                loggedDays = dash.loggedDays,
//                dayTypes = dash.dayTypes,
//                statusState = statusState,
//                onProfileClick = {dashboardViewModel.navigateToProfile()},
//                onStatusIntent = statusViewModel::onIntent,
//                showQuickQuestion = dash.showQuickQuestion,
//                onQuickAnswer = { isPeriodToday ->
//                    dashboardViewModel.onIntent(DashboardIntent.QuickAnswer(isPeriodToday))
//                },
//                trends = {
//                    CycleTrendsRoute(
//                        onNavigateToInsights = onNavigateToInsights,
//                        modifier = Modifier.padding(horizontal = 16.dp),
//                        viewModel = trendsViewModel,
//                    )
//                },
//                recommendations = {
//                    RecommendationSection(viewModel = recommendationViewModel)
//                },
//            )
//
//        }
    }
}

@Composable
private fun PeriodPromptDialog(
    onNewPeriod: () -> Unit,
    onSpotting: () -> Unit,
    onDismiss: () -> Unit,
) {
    AppDialog(
        state = DialogUiState(
            title = "New period or spotting?",
            description = "This is less than 3 weeks after your last period started.",
            confirmButtonText = "New period",
            rejectButtonText = "Spotting",
            onConfirm = onNewPeriod,
            onReject = onSpotting,
            onDismiss = onDismiss,
        )
    )
}

@Composable
fun DashboardScreen(
    header: DashboardHeaderUi,
    today: LocalDate,
    loggedDays: Set<LocalDate>,
    dayTypes: Map<LocalDate, CycleDayType>,
    statusState: CycleStatusState,
    onStatusIntent: (CycleStatusIntent) -> Unit,
    showQuickQuestion: Boolean,
    onQuickAnswer: (Boolean) -> Unit,
    onProfileClick: () -> Unit,
    trends: @Composable () -> Unit,
    recommendations: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selected by rememberSaveable { mutableStateOf(today) }
    var visibleMonth by remember { mutableStateOf(YearMonth.from(today)) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item(key = "header") {
            AnimateOnVisible(key = "header") {
                DashboardHeader(
                    header = header,
                    visibleMonth = visibleMonth,
                    onMonthClick = { /* open month picker */ },
                    modifier = Modifier.padding(horizontal = 16.dp),
                    onProfileClick = onProfileClick,
                )
            }
        }
        item(key = "week") { AnimateOnVisible(key = "week") {
            WeekStrip(
                today = today,
                selected = selected,
                loggedDays = loggedDays,
                dayTypes = dayTypes,
                onSelect = { selected = it },
                onMonthChange = { visibleMonth = it },
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        } }
        if (showQuickQuestion) {
            item(key = "quick") { AnimateOnVisible(key = "quick") {
                QuickQuestionCard(
                    onAnswer = onQuickAnswer,
                    modifier = Modifier.padding(horizontal = 26.dp),
                )
            }
            }
        }
        item(key = "status") { AnimateOnVisible(key = "status") {
            CycleStatusCard(
                state = statusState,
                onIntent = onStatusIntent,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }
        }
        item(key = "recs") { AnimateOnVisible(key = "recs") { recommendations() } }
        item(key = "trends") { AnimateOnVisible(key = "trends") { trends() } }
//        item(key = "spacer") { BottomBarSpacer() }
    }


}