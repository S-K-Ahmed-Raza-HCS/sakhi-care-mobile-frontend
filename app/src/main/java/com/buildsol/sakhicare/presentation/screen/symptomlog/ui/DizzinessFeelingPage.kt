package com.buildsol.sakhicare.presentation.screen.symptomlog.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.buildsol.sakhicare.R
import com.buildsol.sakhicare.presentation.component.AddCustomOptionLink
import com.buildsol.sakhicare.presentation.component.CategoryLabel
import com.buildsol.sakhicare.presentation.component.MultiSelectOptionCard
import com.buildsol.sakhicare.presentation.screen.symptomlog.DizzinessFeelingOption
import com.buildsol.sakhicare.presentation.screen.symptomlog.dizzinessFeelingOptions

@Composable
fun DizzinessFeelingPage(
    selectedFeelings: Set<DizzinessFeelingOption>,
    onFeelingToggled: (DizzinessFeelingOption) -> Unit,
    onCustomFeelingAdded: (String) -> Unit,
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
        TitleText(title = "What does dizziness feel like for you?")
        SubTitleText(subtitle = "Choose all that apply.")


        val columns = 2
        val rows = (dizzinessFeelingOptions.size + columns - 1) / columns

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            for (row in 0 until rows) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    for (col in 0 until columns) {
                        val index = row * columns + col
                        if (index < dizzinessFeelingOptions.size) {
                            val item = dizzinessFeelingOptions[index]
                            Box(modifier = Modifier.weight(1f)) {
                                MultiSelectOptionCard(
                                    modifier = Modifier
                                        .heightIn(min = 100.dp, max = 250.dp),
                                    painter = painterResource(item.iconRes),
                                    label = item.label,
                                    selected = selectedFeelings.contains(item.option),
                                    onClick = { onFeelingToggled(item.option) }
                                )
                            }
                        } else {
                            Box(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        AddCustomOptionLink(onClick = { onCustomFeelingAdded("custom") })
    }
}
