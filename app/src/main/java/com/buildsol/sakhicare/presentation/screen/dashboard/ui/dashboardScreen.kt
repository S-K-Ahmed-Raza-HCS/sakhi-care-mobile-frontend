package com.buildsol.sakhicare.presentation.screen.dashboard.ui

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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.buildsol.sakhicare.core.presentation.dialog.AppDialog
import com.buildsol.sakhicare.core.presentation.dialog.DialogUiState
import com.buildsol.sakhicare.presentation.component.AnimateOnVisible
import com.buildsol.sakhicare.presentation.component.BottomBarSpacer
import com.buildsol.sakhicare.presentation.component.BottomBarWrapper
import com.buildsol.sakhicare.presentation.component.DashboardHeader
import com.buildsol.sakhicare.presentation.component.DashboardHeaderUi
import com.buildsol.sakhicare.presentation.screen.dashboard.CycleDayType
import com.buildsol.sakhicare.presentation.screen.dashboard.CycleStatusEffect
import com.buildsol.sakhicare.presentation.screen.dashboard.CycleStatusIntent
import com.buildsol.sakhicare.presentation.screen.dashboard.CycleStatusState
import com.buildsol.sakhicare.presentation.screen.dashboard.WeekStrip
import com.buildsol.sakhicare.presentation.screen.dashboard.viewmodel.CycleStatusViewModel
import com.buildsol.sakhicare.presentation.screen.dashboard.viewmodel.CycleTrendsViewModel
import com.buildsol.sakhicare.presentation.screen.dashboard.viewmodel.DashboardEffect
import com.buildsol.sakhicare.presentation.screen.dashboard.viewmodel.DashboardIntent
import com.buildsol.sakhicare.presentation.screen.dashboard.viewmodel.DashboardViewModel
import com.buildsol.sakhicare.presentation.screen.dashboard.viewmodel.RecommendationViewModel
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.YearMonth
import kotlin.time.Duration.Companion.milliseconds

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

    var popup by remember { mutableStateOf(false) }
    var showedOnce by remember { mutableStateOf(false) }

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

    LaunchedEffect(Unit){
        if (!showedOnce) {
            delay(1000.milliseconds)
            popup = true
            showedOnce = true
        }
    }
    if (popup) {
        LogDialog(
            avatar = "https://i.pravatar.cc/300?u=user123",
            onContinue = {
                popup = false
                statusViewModel.navigateToLogPeriod()
            },
            circleSize = 88.dp,
            onDismissRequest = { popup = false }
        )
    }

    if (dash.periodPrompt != null) {
        PeriodPromptDialog(
            onNewPeriod = { dashboardViewModel.onIntent(DashboardIntent.ResolvePrompt(true)) },
            onSpotting = { dashboardViewModel.onIntent(DashboardIntent.ResolvePrompt(false)) },
            onDismiss = { dashboardViewModel.onIntent(DashboardIntent.DismissPrompt) },
        )
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        snackbarHost = { SnackbarHost(snackbar) },
    ) { paddingValues ->
        BottomBarWrapper(
            selectedTab = selectedTab,
            onTabSelected = { selectedTab = it },
            onFabClick = { logCb() },
            modifier = Modifier.padding(paddingValues)
        ){
            DashboardScreen(
                modifier = Modifier,
                header = dash.header,
                today = dash.today,
                loggedDays = dash.loggedDays,
                dayTypes = dash.dayTypes,
                statusState = statusState,
                onProfileClick = {},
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

        }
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
                    modifier = Modifier.padding(horizontal = 16.dp),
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
        item(key = "spacer") { BottomBarSpacer() }
    }


}