package com.buildsol.sakhicare.presentation.screen.symptomlog.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.filled.Info
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.buildsol.sakhicare.R
import com.buildsol.sakhicare.presentation.component.CategoryLabel
import com.buildsol.sakhicare.presentation.component.InfoBanner
import com.buildsol.sakhicare.presentation.component.MultiSelectOptionCard
import com.buildsol.sakhicare.presentation.screen.symptomlog.ContextOption
import com.buildsol.sakhicare.presentation.screen.symptomlog.contextOptions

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
            icon = painterResource(R.drawable.ic_context),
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
                            Box(modifier = Modifier.weight(1f)) {
                                MultiSelectOptionCard(
                                    painter = painterResource(item.iconRes),
                                    label = item.label,
                                    selected = selectedContext.contains(item.option),
                                    onClick = { onContextToggled(item.option) }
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
