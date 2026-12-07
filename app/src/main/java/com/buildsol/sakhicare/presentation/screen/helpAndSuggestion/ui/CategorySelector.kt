package com.buildsol.sakhicare.presentation.screen.helpAndSuggestion.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.buildsol.sakhicare.domain.model.HelpSupportCategory

@Composable
fun CategorySelector(
    selected: HelpSupportCategory,
    onSelected: (HelpSupportCategory) -> Unit
) {
    val categories = listOf(
        HelpSupportCategory.SUGGESTION to "Suggestion",
        HelpSupportCategory.NEED_HELP to "Need Help",
        HelpSupportCategory.REPORT to "Report"
    )

    Row(
        modifier = Modifier.fillMaxWidth()
            .padding(10.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        categories.forEach { (category, label) ->

            val isSelected = selected == category

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(30.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        if (isSelected) Color(0xFFD84F7B)
                        else Color(0xFFF0F3F7)
                    )
                    .selectable(
                        selected = isSelected,
                        role = Role.RadioButton,
                        onClick = { onSelected(category) }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    fontSize = 11.sp,
                    color = if (isSelected) {
                        Color.White
                    } else {
                        Color(0xFF8290A5)
                    },
                    fontWeight = if(isSelected){
                        FontWeight.Bold
                    }else{
                        FontWeight.Normal
                    }
                )
            }
        }
    }
}