//package com.buildsol.sakhicare.presentation.screen.fertileWindow.ui
//
//import androidx.compose.foundation.layout.Column
//import androidx.compose.foundation.layout.Spacer
//import androidx.compose.foundation.layout.fillMaxSize
//import androidx.compose.foundation.layout.fillMaxWidth
//import androidx.compose.foundation.layout.height
//import androidx.compose.foundation.layout.padding
//import androidx.compose.foundation.shape.RoundedCornerShape
//import androidx.compose.material3.Card
//import androidx.compose.material3.MaterialTheme
//import androidx.compose.material3.Text
//import androidx.compose.runtime.Composable
//import androidx.compose.runtime.LaunchedEffect
//import androidx.compose.runtime.remember
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.text.font.FontWeight
//import androidx.compose.ui.unit.dp
//import com.buildsol.sakhicare.presentation.screen.estimatedFertileDays.EstimatedFertileWindow
//import com.buildsol.sakhicare.presentation.screen.fertileWindow.FertileWindowReadyViewModel
//import com.buildsol.sakhicare.presentation.screen.whatDoesSakhiDoes.ui.DisclaimerBanner
//import com.buildsol.sakhicare.presentation.screen.whatDoesSakhiDoes.ui.LogoBadge
//import com.buildsol.sakhicare.presentation.screen.whatDoesSakhiDoes.ui.OnboardingContinueButton
//import com.buildsol.sakhicare.presentation.screen.whatDoesSakhiDoes.ui.OnboardingStepHeader
//import com.buildsol.sakhicare.presentation.theme.TextSecondary
//import java.time.format.DateTimeFormatter
//
///**
// * Step 5 / 5 — the summary screen. [window] comes from wherever step 4
// * navigated forward from (see FertileDayView's `onReady` callback); it's
// * passed straight through to Koin so FertileWindowReadyViewModel doesn't
// * need to recompute anything.
// *
// * Has a Back button (unlike the building screen), matching the mockup.
// */
//@Composable
//fun FertileWindowReadyView(
//    window: EstimatedFertileWindow,
//    onBackClick: () -> Unit,
//    onContinue: () -> Unit,
//    modifier: Modifier = Modifier,
//    viewModel: FertileWindowReadyViewModel,
//) {
//    val uiState = viewModel.uiState
//
//    LaunchedEffect(Unit) {
//        viewModel.navigateNext.collect { onContinue() }
//    }
//
//    Column(
//        modifier = modifier
//            .fillMaxSize()
//            .padding(10.dp),
//        horizontalAlignment = Alignment.CenterHorizontally,
//    ) {
//        OnboardingStepHeader(
//            currentStep = uiState.currentStep,
//            totalSteps = uiState.totalSteps,
//            onBackClick = onBackClick,
//        )
//
//        Spacer(Modifier.height(32.dp))
//
//        LogoBadge(modifier = Modifier.align(Alignment.CenterHorizontally))
//
//        Spacer(Modifier.height(20.dp))
//
//        Text(
//            text = "Your fertile-day view is turned on",
//            style = MaterialTheme.typography.headlineSmall,
//        )
//
//        Spacer(Modifier.height(4.dp))
//
//        Text(
//            text = "Sakhi will highlight an estimated fertile window on your calendar " +
//                "using your cycle history.",
//            style = MaterialTheme.typography.bodyMedium,
//            color = TextSecondary,
//        )
//
//        Spacer(Modifier.height(20.dp))
//
//        EstimatedWindowCard(window = uiState.window)
//
//        Spacer(modifier = Modifier.weight(1f))
//
//        OnboardingContinueButton(onClick = viewModel::onContinueClick)
//
//        Spacer(Modifier.height(16.dp))
//
//        DisclaimerBanner(text = "Calendar estimate only. This is not a contraceptive method.")
//    }
//}
//
//@Composable
//private fun EstimatedWindowCard(window: EstimatedFertileWindow, modifier: Modifier = Modifier) {
//    val formatter = remember { DateTimeFormatter.ofPattern("d MMM") }
//
//    Card(
//        modifier = modifier.fillMaxWidth(),
//        shape = RoundedCornerShape(16.dp),
//    ) {
//        Column(
//            modifier = Modifier
//                .fillMaxWidth()
//                .padding(16.dp),
//            horizontalAlignment = Alignment.CenterHorizontally,
//        ) {
//            Text(
//                text = "ESTIMATED WINDOW",
//                style = MaterialTheme.typography.labelSmall,
//                color = TextSecondary,
//            )
//            Spacer(Modifier.height(4.dp))
//            Text(
//                text = "${window.start.format(formatter)} \u2013 ${window.end.format(formatter)}",
//                style = MaterialTheme.typography.headlineSmall,
//                fontWeight = FontWeight.Bold,
//            )
//            Spacer(Modifier.height(4.dp))
//            Text(
//                text = "Based on your cycle history",
//                style = MaterialTheme.typography.bodySmall,
//                color = TextSecondary,
//            )
//        }
//    }
//}