package com.buildsol.sakhicare.presentation.screen.symptomlog.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.filled.Notes
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.buildsol.sakhicare.presentation.component.OnboardingCard

/**
 * Fourth page – notes entry.
 * Mirrors the design in D -5.png.
 */
@Composable
fun NotesPage(
    notes: String,
    onNotesChanged: (String) -> Unit,
    onSave: () -> Unit,
    canProceed: Boolean,
    modifier: Modifier = Modifier
) {
    OnboardingCard(
        modifier = modifier,
        title = "Additional Notes",
        description = "Add any extra details about your symptoms.",
        count = notes.length,
        accentColor = MaterialTheme.colorScheme.primary,
        onIncrement = {},
        onDecrement = {},
        onNext = {
            if (canProceed && notes.isNotEmpty()) onSave()
        },
        onSkip = {},
        canIncrement = false,
        canDecrement = false,
        icon = {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Notes,
                contentDescription = "Notes icon",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(80.dp)
            )
        }
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        OutlinedTextField(
            value = notes,
            onValueChange = onNotesChanged,
            placeholder = { Text("Enter notes here...") },
            modifier = Modifier.fillMaxWidth()
        )
    }
}
