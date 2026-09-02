package com.buildsol.sakhicare.presentation.screen.whatDoesSakhiDoes.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import com.buildsol.sakhicare.presentation.screen.onboarding.ui.OnboardingDimens
import com.buildsol.sakhicare.presentation.theme.DeepRose
import com.buildsol.sakhicare.presentation.theme.SurfaceVariant
import com.buildsol.sakhicare.presentation.theme.TextPrimary
import com.buildsol.sakhicare.presentation.theme.TextSecondary

@Composable
fun SelectionCard(
    icon: Painter,
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null,
    highlightBackgroundOnSelect: Boolean = true,
    trailing: (@Composable () -> Unit)? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val isHighlighted = selected && highlightBackgroundOnSelect

    val scale by animateFloatAsState(
        targetValue = if (isPressed) OnboardingDimens.PressedScale else 1f,
        animationSpec = OnboardingDimens.PressSpring,
        label = "cardScale",
    )
    val background by animateColorAsState(
        targetValue = if (isHighlighted) DeepRose else SurfaceVariant,
        animationSpec = OnboardingDimens.ColorTween,
        label = "cardBackground",
    )
    val titleColor by animateColorAsState(
        targetValue = if (isHighlighted) Color.White else TextPrimary,
        animationSpec = OnboardingDimens.ColorTween,
        label = "cardTitleColor",
    )
    val bodyColor by animateColorAsState(
        targetValue = if (isHighlighted) Color.White.copy(alpha = .9f) else TextSecondary,
        animationSpec = OnboardingDimens.ColorTween,
        label = "cardBodyColor",
    )
    val iconTint by animateColorAsState(
        targetValue = if (isHighlighted) Color.White else DeepRose,
        animationSpec = OnboardingDimens.ColorTween,
        label = "cardIconColor",
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(MaterialTheme.shapes.large)
            .background(background)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .padding(
                horizontal = OnboardingDimens.CardPaddingHorizontal,
                vertical = OnboardingDimens.CardPaddingVertical,
            ),
    ) {
        Row(
            verticalAlignment = if (description != null) Alignment.Top else Alignment.CenterVertically,
        ) {
            Image(
                painter = icon,
                contentDescription = null,
                modifier = Modifier.size(OnboardingDimens.SelectionIconSize),
            )

            Spacer(Modifier.width(OnboardingDimens.SpacingSm))

            Column(Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = titleColor,
                )

                if (description != null) {
                    Spacer(Modifier.height(OnboardingDimens.SpacingXs))

                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = bodyColor,
                    )
                }
            }

            if (trailing != null) {
                Spacer(Modifier.width(OnboardingDimens.SpacingSm))
                trailing()
            }
        }
    }
}
