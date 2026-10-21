package com.buildsol.sakhicare.presentation.screen.dashboard.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Scaffold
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
import com.buildsol.sakhicare.presentation.component.FabBottomBar
import com.buildsol.sakhicare.presentation.component.NavItem
import com.buildsol.sakhicare.presentation.screen.dashboard.CycleStatusEffect
import com.buildsol.sakhicare.presentation.screen.dashboard.CycleStatusIntent
import com.buildsol.sakhicare.presentation.screen.dashboard.CycleStatusState
import com.buildsol.sakhicare.presentation.screen.dashboard.WeekStrip
import com.buildsol.sakhicare.presentation.screen.dashboard.viewmodel.CycleStatusViewModel
import com.buildsol.sakhicare.presentation.screen.dashboard.viewmodel.CycleTrendsViewModel
import com.buildsol.sakhicare.presentation.screen.dashboard.viewmodel.RecommendationViewModel
import java.time.LocalDate
import java.time.YearMonth


@Composable
fun DashboardRoute(
    onNavigateToLogPeriod: () -> Unit,
    onNavigateToEditCycle: () -> Unit,
    onNavigateToInsights: () -> Unit,
    statusViewModel: CycleStatusViewModel = hiltViewModel(),
    trendsViewModel: CycleTrendsViewModel = hiltViewModel(),
    recommendationViewModel: RecommendationViewModel = hiltViewModel(),
) {
    val statusState by statusViewModel.state.collectAsStateWithLifecycle()

    // Without this, the lambdas captured on first composition can go stale
    val logCb by rememberUpdatedState(onNavigateToLogPeriod)
    val editCb by rememberUpdatedState(onNavigateToEditCycle)

    var selected by rememberSaveable { mutableIntStateOf(0) }


    LaunchedEffect(statusViewModel) {
        statusViewModel.effects.collect { effect ->
            when (effect) {
                CycleStatusEffect.NavigateToLogPeriod -> logCb()
                CycleStatusEffect.NavigateToEditCycle -> editCb()
            }
        }
    }

    Scaffold(modifier = Modifier.fillMaxSize().background(Color.Transparent), bottomBar = {
        FabBottomBar(
            items = listOf(
                NavItem("Home", Icons.Default.Home),
                NavItem("My cycle", Icons.Default.WaterDrop),
                NavItem("My patterns", Icons.Default.BarChart),
                NavItem("Get help", Icons.Default.FavoriteBorder)
            ),
            selectedIndex = selected,
            onItemClick = { selected = it },
            onFabClick = { /* open log screen */ }
        ) },
        containerColor = Color.Transparent)
    {paddingValues ->
        DashboardScreen(
            modifier = Modifier.padding(paddingValues),
            statusState = statusState,
            onStatusIntent = statusViewModel::onIntent,
            trends = {
                CycleTrendsRoute(
                    onNavigateToInsights = onNavigateToInsights,
                    viewModel = trendsViewModel,
                )
            },
            recommendations = {
                RecommendationSection(viewModel = recommendationViewModel)
            },
        )
    }
}

@Composable
fun DashboardScreen(
    statusState: CycleStatusState,
    onStatusIntent: (CycleStatusIntent) -> Unit,
    trends: @Composable () -> Unit,
    recommendations: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    val today = remember { LocalDate.now() }
    var selected by rememberSaveable { mutableStateOf(today) } // LocalDate is Serializable
    var visibleMonth by remember { mutableStateOf(YearMonth.from(today)) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // header: streak + month label go here (visibleMonth)

        Box(Modifier.padding(horizontal = 16.dp)) {
            WeekStrip(
                today = today,
                selected = selected,
                loggedDays = emptySet(), // no source for this yet, see below
                onSelect = { selected = it },
                onMonthChange = { visibleMonth = it },
            )
        }

        Box(Modifier.padding(horizontal = 16.dp)) {
            CycleStatusCard(statusState, onStatusIntent) // your ring composable
        }

        recommendations() // no outer padding, see below

        Box(Modifier.padding(horizontal = 16.dp)) { trends() }
    }
}