package com.buildsol.sakhicare.presentation.screen.symptomlog.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.buildsol.sakhicare.presentation.component.CategoryLabel
import com.buildsol.sakhicare.presentation.component.HorizontalChipRow
import com.buildsol.sakhicare.presentation.screen.symptomlog.DurationOption
import com.buildsol.sakhicare.presentation.screen.symptomlog.FrequencyOption
import com.buildsol.sakhicare.presentation.theme.TextSecondary

@Composable
fun FrequencyDurationPage(
    frequency: FrequencyOption?,
    duration: DurationOption?,
    onFrequencySelected: (FrequencyOption) -> Unit,
    onDurationSelected: (DurationOption) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        CategoryLabel(
            icon = androidx.compose.material.icons.Icons.Default.AccessTime,
            text = "TIMING & FREQUENCY"
        )
        TitleText(
            title = "How often and long does it happen?"
        )
        SubTitleText(
            subtitle = "Help us understand your pattern."
        )



        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text(text = "How often do you notice it?", style = MaterialTheme.typography.titleSmall)
            HorizontalChipRow(
                options = listOf("Rarely", "Sometimes", "Often", "Always"),
                selectedOption = frequency?.let {
                    when (it) {
                        FrequencyOption.Rarely -> "Rarely"
                        FrequencyOption.Sometimes -> "Sometimes"
                        FrequencyOption.Often -> "Often"
                        FrequencyOption.Always -> "Always"
                    }
                },
                onOptionSelected = { selected ->
                    onFrequencySelected(
                        when (selected) {
                            "Rarely" -> FrequencyOption.Rarely
                            "Sometimes" -> FrequencyOption.Sometimes
                            "Often" -> FrequencyOption.Often
                            else -> FrequencyOption.Always
                        }
                    )
                }
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text(text = "How long does it usually last?", style = MaterialTheme.typography.titleSmall)
            HorizontalChipRow(
                options = listOf("Under 5 min", "5–15 min", "15–30 min", "Over 30 min"),
                selectedOption = duration?.let {
                    when (it) {
                        DurationOption.Under5Min -> "Under 5 min"
                        DurationOption.FiveTo15Min -> "5–15 min"
                        DurationOption.FifteenTo30Min -> "15–30 min"
                        DurationOption.Over30Min -> "Over 30 min"
                    }
                },
                onOptionSelected = { selected ->
                    onDurationSelected(
                        when (selected) {
                            "Under 5 min" -> DurationOption.Under5Min
                            "5–15 min" -> DurationOption.FiveTo15Min
                            "15–30 min" -> DurationOption.FifteenTo30Min
                            else -> DurationOption.Over30Min
                        }
                    )
                }
            )
        }
    }
}
