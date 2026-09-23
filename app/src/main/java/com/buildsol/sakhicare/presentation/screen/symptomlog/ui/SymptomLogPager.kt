package com.buildsol.sakhicare.presentation.screen.symptomlog.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.buildsol.sakhicare.presentation.component.AppButton
import com.buildsol.sakhicare.presentation.component.SymptomLogTopBar
import com.buildsol.sakhicare.presentation.screen.symptomlog.ContextOption
import com.buildsol.sakhicare.presentation.screen.symptomlog.DizzinessFeelingOption
import com.buildsol.sakhicare.presentation.screen.symptomlog.DurationOption
import com.buildsol.sakhicare.presentation.screen.symptomlog.FrequencyOption
import com.buildsol.sakhicare.presentation.screen.symptomlog.ImpactOption
import com.buildsol.sakhicare.presentation.screen.symptomlog.SymptomLogUiState
import com.buildsol.sakhicare.presentation.screen.symptomlog.TimingOption

@Composable
fun SymptomLogPager(
    uiState: SymptomLogUiState,
    onBackClick: () -> Unit,
    onTimingSelected: (TimingOption) -> Unit,
    onDizzinessFeelingToggled: (DizzinessFeelingOption) -> Unit,
    onCustomFeelingAdded: (String) -> Unit,
    onFrequencySelected: (FrequencyOption) -> Unit,
    onDurationSelected: (DurationOption) -> Unit,
    onImpactToggled: (ImpactOption) -> Unit,
    onContextToggled: (ContextOption) -> Unit,
    onContinueClicked: () -> Unit,
    onPageChanged:(Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val pagerState = rememberPagerState(initialPage = uiState.currentPage, pageCount = { SymptomLogUiState.PAGE_COUNT })

    LaunchedEffect(uiState.currentPage) {
        if (pagerState.currentPage != uiState.currentPage) {
            pagerState.animateScrollToPage(uiState.currentPage)
        }
    }
    LaunchedEffect(pagerState.currentPage) {
        if (pagerState.currentPage != uiState.currentPage) {
            onPageChanged(pagerState.currentPage)
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        SymptomLogTopBar(
            currentStep = uiState.currentPage,
            totalSteps = SymptomLogUiState.PAGE_COUNT,
            onBackClick = onBackClick,
            modifier = Modifier
        )

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f)
                .padding(vertical = 16.dp)
        ) { page ->
            when (page) {
                0 -> DizzinessTimingPage(
                    selectedOption = uiState.dizzinessTiming,
                    onOptionSelected = onTimingSelected
                )
                1 -> DizzinessFeelingPage(
                    selectedFeelings = uiState.crampFeelings,
                    onFeelingToggled = onDizzinessFeelingToggled,
                    onCustomFeelingAdded = onCustomFeelingAdded
                )
                2 -> FrequencyDurationPage(
                    frequency = uiState.frequency,
                    duration = uiState.duration,
                    onFrequencySelected = onFrequencySelected,
                    onDurationSelected = onDurationSelected
                )
                3 -> FunctionalImpactPage(
                    selectedImpacts = uiState.functionalImpacts,
                    onImpactToggled = onImpactToggled
                )
                4 -> SurroundingContextPage(
                    selectedContext = uiState.surroundingContext,
                    onContextToggled = onContextToggled,
                    onContinueClicked = onContinueClicked
                )
            }
        }

//        Row(
//            modifier = Modifier
//                .fillMaxWidth()
//                .padding(16.dp),
//            horizontalArrangement = Arrangement.spacedBy(8.dp),
//            verticalAlignment = Alignment.CenterVertically
//        ) {
//            repeat(SymptomLogUiState.PAGE_COUNT) { index ->
//                Box(
//                    modifier = Modifier
//                        .size(if (index == uiState.currentPage) 10.dp else 8.dp)
//                        .padding(2.dp)
//                ) {
//                    Box(
//                        modifier = Modifier.fillMaxSize(),
//                        contentAlignment = Alignment.Center
//                    ) {
//                        Box(
//                            modifier = Modifier
//                                .fillMaxSize()
//                                .background(
//                                    color = if (index == uiState.currentPage) DeepRose else Color.LightGray,
//                                    shape = MaterialTheme.shapes.small
//                                )
//                        )
//                    }
//                }
//            }
//        }

        val buttonLabel = if (uiState.isLastPage) {
            "Review Preferences →"
        } else {
            "Continue →"
        }
        AppButton(
            label = buttonLabel,
            onClick = onContinueClicked,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
        )
    }
}
