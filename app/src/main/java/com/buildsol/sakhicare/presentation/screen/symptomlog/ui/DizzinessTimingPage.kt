package com.buildsol.sakhicare.presentation.screen.symptomlog.ui

import android.util.Log
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.buildsol.sakhicare.R
import com.buildsol.sakhicare.presentation.component.CategoryLabel
import com.buildsol.sakhicare.presentation.component.SingleSelectOptionCard
import com.buildsol.sakhicare.presentation.screen.symptomlog.TimingOption
import com.buildsol.sakhicare.presentation.screen.symptomlog.timingOptions
import com.buildsol.sakhicare.presentation.screen.whatDoesSakhiDoes.ui.SelectionCard
import com.buildsol.sakhicare.presentation.theme.TextSecondary
import timber.log.Timber

@Composable
fun DizzinessTimingPage(
    selectedOption: TimingOption?,
    onOptionSelected: (TimingOption) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CategoryLabel(
            icon = painterResource(R.drawable.ic_dizziness_spinning),
            text = "DIZZINESS"
        )
        TitleText(
            title = "How often do you experience dizziness?"
        )
        SubTitleText(subtitle = "Select the option that best describes your situation.")

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            timingOptions.forEach { item ->
                SelectionCard(
                    icon = painterResource(item.iconRes),
                    title = item.label,
                    selected = (item.option == selectedOption),
                    onClick = {
                        Timber.tag("TimingOption").d("Selected option: ${item.label}")
                        onOptionSelected(item.option)
                    },
                )
            }
        }
    }
}
