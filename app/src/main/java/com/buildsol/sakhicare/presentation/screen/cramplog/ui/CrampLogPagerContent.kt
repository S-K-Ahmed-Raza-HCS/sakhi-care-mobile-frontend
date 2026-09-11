package com.buildsol.sakhicare.presentation.screen.cramplog.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Notes
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.buildsol.sakhicare.presentation.component.LevelContainer
import com.buildsol.sakhicare.presentation.component.OnboardingCard
import com.buildsol.sakhicare.presentation.component.dropletPath
import com.buildsol.sakhicare.presentation.screen.cramplog.CrampLogUiState
import java.time.LocalDate

private const val PAGE_COUNT = 4

/**
 * Pager content for CrampLog screen with 4 pages:
 * 0 - Date selection
 * 1 - Symptom severity
 * 2 - Flow intensity
 * 3 - Notes
 */
@Composable
fun CrampLogPagerContent(
    uiState: CrampLogUiState,
    onDateSelected: (LocalDate) -> Unit,
    onSymptomSeverityChanged: (Int) -> Unit,
    onFlowIntensityChanged: (Int) -> Unit,
    onSymptomsChanged: (List<String>) -> Unit,
    onNotesChanged: (String) -> Unit,
    onSave: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pagerState = rememberPagerState(initialPage = uiState.currentPage, pageCount = { PAGE_COUNT })

    LaunchedEffect(uiState.currentPage) {
        if (pagerState.currentPage != uiState.currentPage) {
            pagerState.animateScrollToPage(uiState.currentPage)
        }
    }

    Column(
        modifier = modifier.fillMaxSize()
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f)
        ) { page ->
            when (page) {
                0 -> DateSelectionPage(
                    selectedDate = uiState.selectedDate,
                    onDateSelected = onDateSelected
                )
                1 -> SymptomPage(
                    symptomSeverity = uiState.symptomSeverity,
                    symptoms = uiState.symptoms,
                    onSymptomSeverityChanged = onSymptomSeverityChanged,
                    onSymptomsChanged = onSymptomsChanged
                )
                2 -> FlowIntensityPage(
                    flowIntensity = uiState.flowIntensity,
                    onFlowIntensityChanged = onFlowIntensityChanged
                )
                3 -> NotesPage(
                    notes = uiState.notes,
                    onNotesChanged = onNotesChanged,
                    onSave = onSave,
                    canProceed = uiState.canProceedToNext
                )
            }
        }

        // Page indicators
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(PAGE_COUNT) { index ->
                Box(
                    modifier = Modifier
                        .size(if (index == uiState.currentPage) 10.dp else 8.dp)
                        .background(
                            color = if (index == uiState.currentPage) Color(0xFFFD8CA5) else Color.LightGray,
                            shape = MaterialTheme.shapes.small
                        )
                )
            }
        }
    }
}

@Composable
private fun DateSelectionPage(
    selectedDate: LocalDate?,
    onDateSelected: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    OnboardingCard(
        modifier = modifier,
        title = "Select Date",
        description = "Choose the date of your cramps to track them effectively",
        count = selectedDate?.dayOfMonth ?: 1,
        accentColor = Color(0xFFFD8CA5),
        onIncrement = { onDateSelected(LocalDate.now()) },
        onDecrement = {},
        onNext = {},
        onSkip = {},
        canIncrement = false,
        canDecrement = false,
        icon = {
            Icon(
                imageVector = Icons.Default.DateRange,
                contentDescription = "Date icon",
                tint = Color(0xFFFD8CA5),
                modifier = Modifier.size(80.dp)
            )
        }
    )
}

@Composable
private fun SymptomPage(
    symptomSeverity: Int,
    symptoms: List<String>,
    onSymptomSeverityChanged: (Int) -> Unit,
    onSymptomsChanged: (List<String>) -> Unit,
    modifier: Modifier = Modifier
) {
    val symptomOptions = listOf("Cramps", "Back Pain", "Headache", "Nausea", "Bloating")

    OnboardingCard(
        modifier = modifier,
        title = "Symptoms",
        description = "Select your symptoms and their severity",
        count = symptomSeverity,
        accentColor = Color(0xFFFD8CA5),
        onIncrement = { onSymptomSeverityChanged((symptomSeverity + 1).coerceAtMost(10)) },
        onDecrement = { onSymptomSeverityChanged((symptomSeverity - 1).coerceAtLeast(1)) },
        onNext = {},
        onSkip = {},
        canIncrement = symptomSeverity < 10,
        canDecrement = symptomSeverity > 1,
        icon = {
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = "Symptom icon",
                    tint = Color(0xFFFD8CA5),
                    modifier = Modifier.size(60.dp)
                )
            }
        }
    )

    // Symptom chips below the card
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Select Symptoms", style = MaterialTheme.typography.titleMedium)
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            symptomOptions.forEach { symptom ->
                FilterChip(
                    selected = symptoms.contains(symptom),
                    onClick = {
                        val updatedSymptoms = if (symptoms.contains(symptom)) {
                            symptoms - symptom
                        } else {
                            symptoms + symptom
                        }
                        onSymptomsChanged(updatedSymptoms)
                    },
                    label = { Text(symptom) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun FlowIntensityPage(
    flowIntensity: Int,
    onFlowIntensityChanged: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    OnboardingCard(
        modifier = modifier,
        title = "Flow Intensity",
        description = "How intense is your cramp pain today?",
        count = flowIntensity,
        accentColor = Color(0xFFFD8CA5),
        onIncrement = { onFlowIntensityChanged((flowIntensity + 1).coerceAtMost(10)) },
        onDecrement = { onFlowIntensityChanged((flowIntensity - 1).coerceAtLeast(1)) },
        onNext = {},
        onSkip = {},
        canIncrement = flowIntensity < 10,
        canDecrement = flowIntensity > 1,
        icon = {
            LevelContainer(
                modifier = Modifier.size(width = 150.dp, height = 250.dp),
                level = flowIntensity,
                min = 1,
                max = 10,
                fillColorLight = Color(0xFFF48FB1),
                fillColorDark = Color(0xFFD81B60),
                waveHeightPx = 3f,
                emptyColor = Color(0xFFF48FB1).copy(alpha = 0.3f),
                shapePath = ::dropletPath
            )
        }
    )
}

@Composable
private fun NotesPage(
    notes: String,
    onNotesChanged: (String) -> Unit,
    onSave: () -> Unit,
    canProceed: Boolean,
    modifier: Modifier = Modifier
) {
    val keyboardController = LocalSoftwareKeyboardController.current

    OnboardingCard(
        modifier = modifier,
        title = "Additional Notes",
        description = "Add any extra details about your cramps",
        count = notes.length,
        accentColor = Color(0xFFFD8CA5),
        onIncrement = {},
        onDecrement = {},
        onNext = {
            if (canProceed && notes.isNotEmpty()) {
                onSave()
            }
        },
        onSkip = {},
        canIncrement = false,
        canDecrement = false,
        icon = {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Notes,
                contentDescription = "Notes icon",
                tint = Color(0xFFFD8CA5),
                modifier = Modifier.size(80.dp)
            )
        }
    )

    // Notes field below the card
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = notes,
            onValueChange = onNotesChanged,
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp),
            placeholder = { Text("Enter any additional notes...") },
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Done,
                keyboardType = KeyboardType.Text
            ),
            keyboardActions = KeyboardActions(
                onDone = { keyboardController?.hide() }
            )
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CrampLogPagerPreview() {
    var state by remember { mutableStateOf(CrampLogUiState()) }

    CrampLogPagerContent(
        uiState = state,
        onDateSelected = {},
        onSymptomSeverityChanged = {},
        onFlowIntensityChanged = {},
        onSymptomsChanged = {},
        onNotesChanged = {},
        onSave = {},
        onBack = {}
    )
}
