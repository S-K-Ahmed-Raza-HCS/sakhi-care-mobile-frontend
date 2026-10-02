package com.buildsol.sakhicare.presentation.component

import android.graphics.drawable.Icon
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.Dp
import com.buildsol.sakhicare.presentation.theme.IconSize

@Composable
fun SakhiIcon(
    painter: Painter,
    contentDescription: String? = null,
    size: Dp = IconSize.medium,
    color : Color = MaterialTheme.colorScheme.primary
){
    Icon(
        painter = painter,
        contentDescription = contentDescription,
        modifier = Modifier.size(size),
        tint = color
    )
}