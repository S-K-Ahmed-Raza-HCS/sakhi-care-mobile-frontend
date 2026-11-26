package com.buildsol.sakhicare.presentation.screen.onboarding.component

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.buildsol.sakhicare.presentation.component.SakhiHtmlText


@Composable
@Preview(showBackground = true)
fun SakhiCheckboxRow(
    checked: Boolean = false,
    onCheckedChange: (Boolean) -> Unit = {},
    onLinkClick: (String) -> Unit = {},
    html: String = "<p>loremIpsum</p>",
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(interactionSource = remember{MutableInteractionSource()}, indication = null){
                onCheckedChange(!checked)
            },
        verticalAlignment = Alignment.Top,
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary),
        )
        SakhiHtmlText(
            html = html,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier
                .weight(1f)
                .padding(top = 12.dp, end = 4.dp),
            onLinkClick = onLinkClick
        )
    }
}