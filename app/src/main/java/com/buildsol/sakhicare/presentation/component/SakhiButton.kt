package com.buildsol.sakhicare.presentation.component

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

enum class SakhiButtonVariant {
    Primary,
    Secondary,
    Outlined,
    Text
}

@Composable
fun SakhiButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: SakhiButtonVariant = SakhiButtonVariant.Primary,
    enabled: Boolean = true,
    isLoading: Boolean = false,
) {
    val buttonEnabled = enabled && !isLoading

    when (variant) {
        SakhiButtonVariant.Primary -> Button(
            onClick = onClick,
            modifier = modifier,
            enabled = buttonEnabled,
            shape = MaterialTheme.shapes.medium,
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        ) {
            if (isLoading) {
                SakhiProgress(
                    color = MaterialTheme.colorScheme.onPrimary,
                    size = 20.dp,
                )
            } else {
                Text(text)
            }
        }

        SakhiButtonVariant.Secondary -> Button(
            onClick = onClick,
            modifier = modifier,
            enabled = buttonEnabled,
            shape = MaterialTheme.shapes.medium,
            colors = ButtonDefaults.buttonColors(),
        ) {
            if (isLoading) {
                SakhiProgress(
                    color = MaterialTheme.colorScheme.onSecondary,
                    size = 20.dp,
                )
            } else {
                Text(text)
            }
        }

        SakhiButtonVariant.Outlined -> OutlinedButton(
            onClick = onClick,
            modifier = modifier,
            enabled = buttonEnabled,
            shape = MaterialTheme.shapes.medium,
        ) {
            if (isLoading) SakhiProgress(size = 20.dp) else Text(text)
        }

        SakhiButtonVariant.Text -> TextButton(
            onClick = onClick,
            modifier = modifier,
            enabled = buttonEnabled,
        ) {
            if (isLoading) SakhiProgress(size = 20.dp) else Text(text)
        }
    }
}
