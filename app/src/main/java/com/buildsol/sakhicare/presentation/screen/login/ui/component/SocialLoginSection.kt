package com.buildsol.sakhicare.presentation.screen.login.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun SocialLoginSection(
    googleIcon: Int,
    appleIcon: Int,
    onGoogleClick: () -> Unit,
    onAppleClick: () -> Unit
) {
    Column(
        modifier = Modifier.widthIn(max = 520.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        ContinueWithButton(
            way = "Google",
            icon = googleIcon,
            onClick = onGoogleClick
        )

        ContinueWithButton(
            way = "Apple",
            icon = appleIcon,
            onClick = onAppleClick
        )
    }
}

