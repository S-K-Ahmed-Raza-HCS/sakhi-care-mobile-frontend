package com.buildsol.sakhicare.presentation.screen.onboarding.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.dp
import com.buildsol.sakhicare.presentation.component.SakhiIcon
import com.buildsol.sakhicare.presentation.theme.IconSize
import com.buildsol.sakhicare.presentation.theme.SakhiIconBoxDefaultContainer
import com.buildsol.sakhicare.presentation.theme.SakhiIconBoxDefaultTint

@Composable
fun SakhiIconBox(
    icon: Painter,
    modifier: Modifier = Modifier,
    tint: Color = SakhiIconBoxDefaultTint,
    containerColor: Color = SakhiIconBoxDefaultContainer,
) {
    Box(
        modifier = modifier
            .size(48.dp)
            .background(containerColor, MaterialTheme.shapes.medium),
        contentAlignment = Alignment.Center,
    ) {
        SakhiIcon(painter = icon, size = IconSize.medium, color = tint)
    }
}