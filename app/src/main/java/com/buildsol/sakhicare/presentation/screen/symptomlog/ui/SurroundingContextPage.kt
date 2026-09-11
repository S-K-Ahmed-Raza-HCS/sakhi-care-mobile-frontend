package com.buildsol.sakhicare.presentation.screen.symptomlog.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.buildsol.sakhicare.presentation.component.CategoryLabel
import com.buildsol.sakhicare.presentation.component.InfoBanner
import com.buildsol.sakhicare.presentation.component.MultiSelectOptionCard
import com.buildsol.sakhicare.presentation.screen.symptomlog.ContextOption
import com.buildsol.sakhicare.presentation.screen.symptomlog.contextOptions
import com.buildsol.sakhicare.presentation.theme.TextSecondary

@Composable
fun SurroundingContextPage(
    selectedContext: Set<ContextOption>,
    onContextToggled: (ContextOption) -> Unit,
    onContinueClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CategoryLabel(
            icon = androidx.compose.material.icons.Icons.Default.Info,
            text = "SURROUNDING CONTEXT"
        )

        TitleText(
            title = "What was happening around the time?",

        )
        SubTitleText(
            subtitle = "This helps us spot patterns — not to diagnose.",

        )



        InfoBanner(
            text = "Sakhi records context to help you spot patterns — not to diagnose.",
            modifier = Modifier.padding(vertical = 8.dp)
        )

        val columns = 2
        val rows = (contextOptions.size + columns - 1) / columns

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            for (row in 0 until rows) {
                androidx.compose.foundation.layout.Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    for (col in 0 until columns) {
                        val index = row * columns + col
                        if (index < contextOptions.size) {
                            val item = contextOptions[index]
                            androidx.compose.foundation.layout.Box(modifier = Modifier.weight(1f)) {
                                MultiSelectOptionCard(
                                    emoji = item.emoji,
                                    label = item.label,
                                    selected = selectedContext.contains(item.option),
                                    onClick = { onContextToggled(item.option) }
                                )
                            }
                        } else {
                            androidx.compose.foundation.layout.Box(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}
