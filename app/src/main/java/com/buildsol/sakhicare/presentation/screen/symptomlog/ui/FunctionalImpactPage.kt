package com.buildsol.sakhicare.presentation.screen.symptomlog.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.filled.Accessibility
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.buildsol.sakhicare.presentation.component.CategoryLabel
import com.buildsol.sakhicare.presentation.component.MultiSelectOptionCard
import com.buildsol.sakhicare.presentation.screen.symptomlog.ImpactOption
import com.buildsol.sakhicare.presentation.screen.symptomlog.impactOptions
import com.buildsol.sakhicare.presentation.theme.TextSecondary

@Composable
fun FunctionalImpactPage(
    selectedImpacts: Set<ImpactOption>,
    onImpactToggled: (ImpactOption) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CategoryLabel(
            icon = androidx.compose.material.icons.Icons.Default.Accessibility,
            text = "FUNCTIONAL IMPACT"
        )


        TitleText(
            title = "What does it make harder for you?"
        )
        SubTitleText(
            subtitle = "Choose all that apply."
        )



        val columns = 2
        val rows = (impactOptions.size + columns - 1) / columns

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            for (row in 0 until rows) {
                androidx.compose.foundation.layout.Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    for (col in 0 until columns) {
                        val index = row * columns + col
                        if (index < impactOptions.size) {
                            val item = impactOptions[index]
                            Box(modifier = Modifier.weight(1f)) {
                                MultiSelectOptionCard(
                                    emoji = item.emoji,
                                    label = item.label,
                                    selected = selectedImpacts.contains(item.option),
                                    onClick = { onImpactToggled(item.option) }
                                )
                            }
                        } else {
                            Box(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}
