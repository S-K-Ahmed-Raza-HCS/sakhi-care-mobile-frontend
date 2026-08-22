package com.buildsol.sakhicare.presentation.screen.login.ui.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.buildsol.sakhicare.presentation.screen.login.ui.AuthMode

@Composable
fun SecondaryAuthAction(
    mode: AuthMode,
    onClick: () -> Unit
) {
    when (mode) {
        AuthMode.LOGIN -> {
            Text(
                text = "Forgot your password?",
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth(),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }

        AuthMode.REGISTER -> {
            Text(
                text = "Already have an account? Log in",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }

        AuthMode.FORGOT_PASSWORD -> {
            Text(
                text = "Back to log in",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
