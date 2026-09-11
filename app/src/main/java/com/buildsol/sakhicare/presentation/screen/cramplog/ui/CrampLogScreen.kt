@file:Suppress("UNUSED_VARIABLE")

package com.buildsol.sakhicare.presentation.screen.cramplog.ui

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.buildsol.sakhicare.presentation.screen.cramplog.CrampLogViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * CrampLog screen - collects ViewModel state and passes callbacks to pager
 */
@Composable
fun CrampLogScreen(
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {},
    viewModel: CrampLogViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    CrampLogPagerContent(
        uiState = uiState,
        onDateSelected = viewModel::onDateSelected,
        onSymptomSeverityChanged = viewModel::onSymptomSeverityChanged,
        onFlowIntensityChanged = viewModel::onFlowIntensityChanged,
        onSymptomsChanged = viewModel::onSymptomsChanged,
        onNotesChanged = viewModel::onNotesChanged,
        onSave = {
            // Use a default profileId for now - in real app this would come from auth state
            viewModel.onSave()
            Toast.makeText(context, "Cramp log saved!", Toast.LENGTH_SHORT).show()
        },
        onBack = onBack,
        modifier = modifier
    )
}
