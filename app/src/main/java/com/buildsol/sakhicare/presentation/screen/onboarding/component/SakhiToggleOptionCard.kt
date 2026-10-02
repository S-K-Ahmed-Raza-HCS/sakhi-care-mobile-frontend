package com.buildsol.sakhicare.presentation.screen.onboarding.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.buildsol.sakhicare.presentation.component.SakhiHtmlSubheading
import com.buildsol.sakhicare.presentation.component.SakhiIcon

@Composable
fun SakhiToggleOptionCard(
    icon: Painter,
    title: String, // HTML
    iconTint: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    // Press scale — a subtle "squeeze" that makes the card feel tappable.
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = tween(110),
        label = "toggle_press",
    )

    // Border width animates when selection changes.
    val borderWidth by animateFloatAsState(
        targetValue = if (selected) 2f else 1f,
        animationSpec = tween(180),
        label = "toggle_border",
    )

    Column(
        modifier = modifier
            .clip(MaterialTheme.shapes.medium)
            .border(
                width = borderWidth.dp,
                color = if (selected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                shape = MaterialTheme.shapes.medium,
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        SakhiIcon(painter = icon, color = iconTint)
        SakhiHtmlSubheading(html = title)
    }
}