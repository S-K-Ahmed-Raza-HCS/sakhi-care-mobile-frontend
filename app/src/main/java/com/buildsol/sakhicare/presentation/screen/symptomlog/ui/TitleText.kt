package com.buildsol.sakhicare.presentation.screen.symptomlog.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import com.buildsol.sakhicare.presentation.theme.TextSecondary

@Composable
fun TitleText(
    title:String,
    color: Color = MaterialTheme.colorScheme.onSurface
){
    Text(
        text = title,
        style = MaterialTheme.typography.headlineMedium,
        color = color,
        letterSpacing = 0.sp
    )
}

@Composable
fun SubTitleText(
    subtitle:String,
    color: Color =TextSecondary
){
    Text(
        text = subtitle,
        style = MaterialTheme.typography.bodyMedium,
        color = color
    )
}

