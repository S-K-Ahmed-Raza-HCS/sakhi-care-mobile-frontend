package com.buildsol.sakhicare.presentation.screen.onboarding.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.buildsol.sakhicare.R
import com.buildsol.sakhicare.presentation.component.SakhiIconButton
import com.buildsol.sakhicare.presentation.theme.IconSize

@Composable
@Preview
fun SakhiOnboardingTopBar(
    stepCount: Int = 1,
    currentStep: Int = 5,
    onBackClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxWidth().size(IconSize.small), contentAlignment = Alignment.Center) {
        if (currentStep > 1) {
            SakhiIconButton(
                painter = painterResource(R.drawable.ic_back),
                contentDescription = "Back",
                onClick = onBackClick,
                modifier = Modifier.align(Alignment.CenterStart)
                    .size(IconSize.small),
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(0.35f),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            repeat(stepCount) { index ->
                Spacer(
                    Modifier
                        .weight(1f)
                        .height(4.dp)
                        .background(
                            MaterialTheme.colorScheme.primary.copy(
                                alpha = if (index < currentStep) 1f else 0.15f
                            ),
                            RoundedCornerShape(2.dp),
                        )
                )
            }
        }
    }
}
