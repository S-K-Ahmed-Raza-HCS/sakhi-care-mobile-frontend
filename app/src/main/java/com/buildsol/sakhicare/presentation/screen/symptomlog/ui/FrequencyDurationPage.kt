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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.buildsol.sakhicare.R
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
            icon = painterResource(R.drawable.ic_timing_frequency),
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
                options = listOf("Rarely", "Once in a while", "Few times a week", "Almost daily","Many time a day"),
                selectedOption = frequency?.let {
                    when (it) {
                        FrequencyOption.Rarely -> "Rarely"
                        FrequencyOption.OnceInAWhile -> "Once in a while"
                        FrequencyOption.AFewTimesAWeek -> "Few times a week"
                        FrequencyOption.AlmostDaily -> "Almost daily"
                        FrequencyOption.ManyTimesADay -> "Many time a day"
                    }
                },
                onOptionSelected = { selected ->
                    onFrequencySelected(
                        when (selected) {
                            "Rarely" -> FrequencyOption.Rarely
                            "Once in a while" -> FrequencyOption.OnceInAWhile
                            "Few times a week" -> FrequencyOption.AFewTimesAWeek
                            "Almost daily" -> FrequencyOption.AlmostDaily
                            else -> FrequencyOption.ManyTimesADay
                        }
                    )
                }
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text(text = "How long does it usually last?", style = MaterialTheme.typography.titleSmall)
            HorizontalChipRow(
                options = listOf("Few moments", "Several minutes", "An hour or more", "Varies"),
                selectedOption = duration?.let {
                    when (it) {
                        DurationOption.AFewMoments -> "Few moments"
                        DurationOption.SeveralMinutes -> "Several minutes"
                        DurationOption.AnHourOrMore -> "An hour or more"
                        DurationOption.ItVaries -> "Varies"
                    }
                },
                onOptionSelected = { selected ->
                    onDurationSelected(
                        when (selected) {
                            "Few moments" -> DurationOption.AFewMoments
                            "Several minutes" -> DurationOption.SeveralMinutes
                            "An hour or more" -> DurationOption.AnHourOrMore
                            else -> DurationOption.ItVaries
                        }
                    )
                }
            )
        }
    }
}
