package com.buildsol.sakhicare.presentation.screen.onboarding.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import com.buildsol.sakhicare.presentation.component.SakhiButton
import com.buildsol.sakhicare.presentation.component.SakhiButtonVariant

@Composable
fun FamilyMemberButton(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // A quick spring bounce when selection flips on — makes picking feel deliberate and rewarding
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.04f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 400f),
        label = "family_member_select",
    )

    SakhiButton(
        text = text,
        onClick = onClick,
        variant = if (selected) {
            SakhiButtonVariant.Primary
        } else {
            SakhiButtonVariant.Outlined
        },
        modifier = modifier
            .graphicsLayer { scaleX = scale; scaleY = scale },
    )
}