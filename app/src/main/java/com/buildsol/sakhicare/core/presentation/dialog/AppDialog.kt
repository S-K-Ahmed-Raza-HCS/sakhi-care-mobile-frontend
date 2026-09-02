package com.buildsol.sakhicare.core.presentation.dialog

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import com.buildsol.sakhicare.R
import com.buildsol.sakhicare.presentation.theme.SakhiCareTheme
import com.buildsol.sakhicare.presentation.theme.iconSizes

@Composable
fun AppDialog(
    state: DialogUiState
) {
    AlertDialog(
        onDismissRequest = state.onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        titleContentColor = MaterialTheme.colorScheme.onSurface,
        textContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        shape = MaterialTheme.shapes.medium,
        confirmButton = {
            TextButton(onClick = state.onConfirm) {
                Text(
                    text = state.confirmButtonText,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        },
        dismissButton = {
            TextButton(onClick = state.onDismiss) {
                Text(
                    text =  state.dismissButtonText,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        icon = {
            if (state.icon != null) {
                Image(
                    painter = painterResource(id = state.icon),
                    contentDescription = null,
                    modifier = Modifier.size(MaterialTheme.iconSizes.large)
                )
            }
        },
        title = {
            Text(
                text = state.title,
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = state.description?.let {
            {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    )
}

@Preview
@Composable
fun AppDialogPreview() {
    SakhiCareTheme {
        Box(modifier = Modifier.fillMaxSize()){
            AppDialog(
                DialogUiState(onDismiss = {},
                onConfirm = {},
                title = "Do you want to leave ?",
                description = "This will take you out of the app.",
                icon = R.drawable.sakhi_care_flower)
            )
        }
    }
}