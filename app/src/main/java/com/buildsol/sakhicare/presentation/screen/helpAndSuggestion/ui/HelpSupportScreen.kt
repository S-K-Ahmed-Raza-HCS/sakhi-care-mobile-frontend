package com.buildsol.sakhicare.presentation.screen.helpAndSuggestion.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.buildsol.sakhicare.domain.model.HelpSupportCategory
import com.buildsol.sakhicare.presentation.component.BackButton
import com.buildsol.sakhicare.presentation.screen.helpAndSuggestion.HelpSupportUiState
import com.buildsol.sakhicare.presentation.screen.helpAndSuggestion.HelpSupportViewModel
import com.buildsol.sakhicare.presentation.screen.settings.SettingsAction
import com.buildsol.sakhicare.presentation.theme.SakhiCareTheme


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HelpSupportRoute(
    modifier: Modifier,
    onBackClick: () -> Unit,
    viewModel: HelpSupportViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()


    Scaffold(modifier = modifier.fillMaxSize(),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Help & Suggestions",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    BackButton(
                        modifier = Modifier.size(34.dp)
                            .padding(start = 10.dp),
                        onBack = { onBackClick() }
                    )
                }
            )
        }
    ) {paddingValues ->
        HelpSupportScreen(
            modifier = modifier.padding(paddingValues),
            state = state,
            onBackClick = onBackClick,
            onCategorySelected = viewModel::onCategorySelected,
            onMessageChanged = viewModel::onMessageChanged,
            onSubmit = viewModel::submit,
            onSubmissionHandled = viewModel::resetSubmission
        )
    }

}

@Composable
fun HelpSupportScreen(
    modifier: Modifier,
    state: HelpSupportUiState,
    onBackClick: () -> Unit,
    onCategorySelected: (HelpSupportCategory) -> Unit,
    onMessageChanged: (String) -> Unit,
    onSubmit: () -> Unit,
    onSubmissionHandled: () -> Unit
) {
    LaunchedEffect(state.isSubmitted) {
        if (state.isSubmitted) {
            onSubmissionHandled()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFFFFEFD))
            .imePadding()
            .padding(horizontal = 28.dp)
    ) {

        Spacer(Modifier.height(12.dp))


        Spacer(Modifier.height(13.dp))

        Text(
            text = "Share a suggestion, report an issue, or ask for help.",
            fontSize = 13.sp,
            color = Color(0xFF8290A5)
        )

        Spacer(Modifier.height(9.dp))

        CategorySelector(
            selected = state.category,
            onSelected = onCategorySelected
        )

        Spacer(Modifier.height(13.dp))

        MessageInput(
            message = state.message,
            onMessageChanged = onMessageChanged
        )

        state.error?.let { error ->
            Text(
                text = error,
                color = Color(0xFFC43E4E),
                fontSize = 11.sp,
                modifier = Modifier.padding(top = 6.dp)
            )
        }

        Spacer(Modifier.weight(1f))

        Button(
            onClick = onSubmit,
            enabled = state.canSubmit,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
            )
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(19.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
            } else {
                Text(
                    text = "Send",
                    fontSize = 14.sp,
                    color = Color.White
                )
            }
        }

        Spacer(Modifier.height(24.dp))
    }
}

@Preview(
    name = "Help & Suggestions",
    showBackground = true,
    showSystemUi = true,
    widthDp = 360,
    heightDp = 800
)
@Composable
private fun HelpSupportScreenPreview() {
    SakhiCareTheme {
        HelpSupportScreen(
            state = HelpSupportUiState(
                category = HelpSupportCategory.SUGGESTION,
                message = "I would like to share an idea to improve our workflow or have a quick chat with someone about next steps."
            ),
            onBackClick = {},
            onCategorySelected = {},
            onMessageChanged = {},
            onSubmit = {},
            onSubmissionHandled = {},
            modifier = Modifier
        )
    }
}