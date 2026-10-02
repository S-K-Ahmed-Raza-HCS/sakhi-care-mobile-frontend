package com.buildsol.sakhicare.presentation.screen.onboarding.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.buildsol.sakhicare.presentation.component.SakhiButton
import com.buildsol.sakhicare.presentation.component.SakhiButtonVariant

@Composable
fun FamilyMemberButton(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    SakhiButton(
        text = text,
        onClick = onClick,
        variant = if (selected) {
            SakhiButtonVariant.Primary
        } else {
            SakhiButtonVariant.Outlined
        },
        modifier = modifier,
    )
}