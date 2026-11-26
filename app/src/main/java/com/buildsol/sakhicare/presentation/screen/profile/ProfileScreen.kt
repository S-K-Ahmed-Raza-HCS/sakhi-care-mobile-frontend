package com.buildsol.sakhicare.presentation.screen.profile

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.PersonRemove
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.R
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.buildsol.sakhicare.presentation.component.BackButton
import com.buildsol.sakhicare.presentation.component.ProfileAvatar
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToFirstScreen: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                ProfileEvent.NavigateBack -> onNavigateBack()
                ProfileEvent.NavigateToSignIn -> onNavigateToFirstScreen()
                // launch so a visible snackbar doesn't block the next event
                is ProfileEvent.ShowMessage -> this@LaunchedEffect.launch {
                    snackbarHostState.showSnackbar(event.message)
                }
            }
        }
    }

    ProfileScreenContent(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onAction = viewModel::onAction
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProfileScreenContent(
    uiState: ProfileUiState,
    snackbarHostState: SnackbarHostState,
    onAction: (ProfileAction) -> Unit
) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "EDIT PROFILE",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                   BackButton(
                       modifier = Modifier.size(34.dp)
                           .padding(start = 10.dp),
                       onBack = { onAction(ProfileAction.BackClicked) }
                   )
                },
                actions = {
                    ProfileOverflowMenu(
                        enabled = !uiState.isBusy,
                        onDeleteAccount = { onAction(ProfileAction.DeleteAccountClicked) },
                        onLogout = { onAction(ProfileAction.LogoutClicked) }
                    )
                }
            )
        },
        bottomBar = {
            if (uiState.profile != null) {
                Button(
                    onClick = { onAction(ProfileAction.SaveClicked) },
                    enabled = uiState.canSave,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                        .height(52.dp)
                ) {
                    if (uiState.isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.size(8.dp))
                        Text("Saving...")
                    } else {
                        Text("Save Changes")
                    }
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentAlignment = Alignment.Center
        ) {
            when {
                uiState.isLoading ||
                uiState.profile != null -> ProfileForm(uiState = uiState, onAction = onAction)

//                uiState.isLoading -> CircularProgressIndicator()

                uiState.error != null -> {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Couldn't load profile", style = MaterialTheme.typography.titleLarge)
                        Text(uiState.error, style = MaterialTheme.typography.bodyMedium)
                        Button(onClick = { onAction(ProfileAction.RetryClicked) }) {
                            Text("Retry")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileForm(
    uiState: ProfileUiState,
    onAction: (ProfileAction) -> Unit
) {
    val profile = uiState.profile ?: return
    val focusManager = LocalFocusManager.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(Modifier.height(4.dp))

        ProfileAvatar(
            name = profile.name,
            avatarUrl = profile.avatarUrl,
            size = 112.dp
        )

        LabeledField(label = "Name") {
            ProfileTextField(
                value = uiState.name,
                onValueChange = { onAction(ProfileAction.NameChanged(it)) },
                enabled = !uiState.isBusy,
                isError = uiState.isNameError,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Next
                )
            )
        }

        LabeledField(label = "Email") {
            // Read-only: the API only accepts name and age changes
            ProfileTextField(
                value = profile.email,
                onValueChange = {},
                enabled = false,
                trailingIcon = com.buildsol.sakhicare.R.drawable.sealcheck
            )
        }

        LabeledField(label = "Age") {
            ProfileTextField(
                value = uiState.age,
                onValueChange = { onAction(ProfileAction.AgeChanged(it)) },
                enabled = !uiState.isBusy,
                isError = uiState.isAgeError,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = { focusManager.clearFocusAndSave(onAction) }
                )
            )
        }

        Spacer(Modifier.height(8.dp))
    }
}

private fun FocusManager.clearFocusAndSave(onAction: (ProfileAction) -> Unit) {
    clearFocus()
    onAction(ProfileAction.SaveClicked)
}

@Composable
private fun LabeledField(
    label: String,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold
        )
        content()
    }
}

@Composable
private fun ProfileTextField(
    value: String,
    onValueChange: (String) -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    @DrawableRes trailingIcon: Int? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default
) {
    val borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp),
        enabled = enabled,
        isError = isError,
        singleLine = true,
        shape = RoundedCornerShape(8.dp),
        textStyle = MaterialTheme.typography.bodyMedium.copy(
            fontSize = 14.sp
        ),
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
//        contentPadding = PaddingValues(
//            horizontal = 12.dp,
//            vertical = 4.dp
//        ),
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedBorderColor = borderColor,
            disabledBorderColor = borderColor,
            disabledTextColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        ),
        trailingIcon = {
            trailingIcon?.let {
                Icon(
                    painter = painterResource(it),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                    tint = Color(0xFF2F9E5B)
                )
            }
        }
    )
}
@Composable
private fun ProfileOverflowMenu(
    enabled: Boolean,
    onDeleteAccount: () -> Unit,
    onLogout: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        IconButton(onClick = { expanded = true }, enabled = enabled) {
            Icon(Icons.Default.MoreVert, contentDescription = "More options")
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            DropdownMenuItem(
                text = { Text("Delete Account") },
                leadingIcon = { Icon(Icons.Outlined.PersonRemove, contentDescription = null) },
                onClick = {
                    expanded = false
                    onDeleteAccount()
                }
            )
            DropdownMenuItem(
                text = { Text("Log out") },
                leadingIcon = {
                    Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = null)
                },
                onClick = {
                    expanded = false
                    onLogout()
                }
            )
        }
    }
}