package com.buildsol.sakhicare.presentation.screen.auth.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.buildsol.sakhicare.presentation.component.BackButton
import com.buildsol.sakhicare.presentation.screen.auth.AuthAction
import com.buildsol.sakhicare.presentation.screen.auth.AuthEvent
import com.buildsol.sakhicare.presentation.screen.auth.AuthMode
import com.buildsol.sakhicare.presentation.screen.auth.AuthUiState
import com.buildsol.sakhicare.presentation.screen.auth.AuthViewModel
import com.buildsol.sakhicare.presentation.screen.auth.components.AnimatedErrorText
import com.buildsol.sakhicare.presentation.screen.auth.components.AuthPasswordField
import com.buildsol.sakhicare.presentation.screen.auth.components.AuthPrimaryButton
import com.buildsol.sakhicare.presentation.screen.auth.components.AuthTextField
import com.buildsol.sakhicare.presentation.screen.auth.components.GoogleButton
import com.buildsol.sakhicare.presentation.screen.auth.components.OtpDialog
import com.buildsol.sakhicare.presentation.screen.auth.components.StaggeredEntrance

private const val ANIM_MS = 320

@Composable
fun AuthRoot(
    viewModel: AuthViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToHome: () -> Unit,
    onNavigateToForgotPassword: () -> Unit,
    onNavigateToTerms: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Navigation is a one-shot event. A state flag would fire again after rotation.
    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                AuthEvent.NavigateBack -> onNavigateBack()
                AuthEvent.NavigateToHome -> onNavigateToHome()
                AuthEvent.NavigateToForgotPassword -> onNavigateToForgotPassword()
                AuthEvent.NavigateToTerms -> onNavigateToTerms()
            }
        }
    }

    AuthScreen(
        uiState = uiState,
        onAction = viewModel::onAction,
        modifier = modifier
    )
}

@Composable
fun AuthScreen(
    uiState: AuthUiState,
    onAction: (AuthAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current

    // Saveable, so the entrance animation does not replay after rotation
    var started by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) { started = true }

    val submit = {
        focusManager.clearFocus()
        onAction(
            if (uiState.mode == AuthMode.LOGIN) AuthAction.LoginClicked else AuthAction.RegisterClicked
        )
    }

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        val pad = paddingValues
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            BackButton(
                onBack = { onAction(AuthAction.BackClicked) },
                modifier = Modifier.align(Alignment.Start)
            )
            Spacer(Modifier.height(46.dp))

            StaggeredEntrance(visible = started, delayMillis = 0) {
                AuthHeader(mode = uiState.mode)
            }

            Spacer(Modifier.height(24.dp))

            StaggeredEntrance(visible = started, delayMillis = 80) {
                Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                    AuthTabSwitcher(
                        mode = uiState.mode,
                        onModeChange = { onAction(AuthAction.ModeChanged(it)) }
                    )

                    AnimatedContent(
                        targetState = uiState.mode,
                        transitionSpec = { modeTransition() },
                        label = "authForm"
                    ) { mode ->
                        when (mode) {
                            AuthMode.LOGIN -> LoginFields(uiState, onAction, onDone = submit)
                            AuthMode.REGISTER -> RegisterFields(uiState, onAction, onDone = submit)
                        }
                    }

                    AnimatedErrorText(message = uiState.formError)

                    AuthPrimaryButton(
                        text = if (uiState.mode == AuthMode.LOGIN) "Log In" else "Register",
                        onClick = submit,
                        isLoading = uiState.isLoading
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            StaggeredEntrance(visible = started, delayMillis = 160) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    AnimatedContent(
                        targetState = uiState.mode,
                        transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(150)) },
                        label = "socialLabel"
                    ) { mode ->
                        Text(
                            text = if (mode == AuthMode.LOGIN) "Or login with" else "Or Sign up with",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    GoogleButton(
                        text = if (uiState.mode == AuthMode.LOGIN) {
                            "Log In with Google"
                        } else {
                            "Sign up with Google"
                        },
                        enabled = !uiState.isLoading,
                        onClick = { onAction(AuthAction.GoogleClicked(context)) }
                    )
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }

    if (uiState.otp.isVisible) {
        OtpDialog(
            email = uiState.email,
            state = uiState.otp,
            onCodeChange = { onAction(AuthAction.OtpCodeChanged(it)) },
            onVerify = { onAction(AuthAction.OtpVerifyClicked) },
            onResend = { onAction(AuthAction.OtpResendClicked) },
            onDismiss = { onAction(AuthAction.OtpDismissed) }
        )
    }

    if (uiState.showRestoreDialog) {
        AlertDialog(
            onDismissRequest = { onAction(AuthAction.RestoreDialogDismissed) },
            title = { Text("Restore your account?") },
            text = {
                Text("This account is scheduled for deletion. Restore it to log in again.")
            },
            confirmButton = {
                TextButton(onClick = { onAction(AuthAction.RestoreAccountConfirmed) }) {
                    Text("Restore")
                }
            },
            dismissButton = {
                TextButton(onClick = { onAction(AuthAction.RestoreDialogDismissed) }) {
                    Text("Cancel")
                }
            }
        )
    }
}

/** Slides in the direction of the tab that was tapped. */
private fun AnimatedContentTransitionScope<AuthMode>.modeTransition(): ContentTransform {
    val direction = if (targetState.ordinal > initialState.ordinal) 1 else -1
    return (slideInHorizontally(tween(ANIM_MS)) { fullWidth -> direction * fullWidth / 4 } +
        fadeIn(tween(ANIM_MS))) togetherWith
        (slideOutHorizontally(tween(ANIM_MS)) { fullWidth -> -direction * fullWidth / 4 } +
            fadeOut(tween(ANIM_MS / 2)))
}

@Composable
private fun AuthHeader(mode: AuthMode) {
    AnimatedContent(
        targetState = mode,
        transitionSpec = { fadeIn(tween(250, delayMillis = 100)) togetherWith fadeOut(tween(150)) },
        label = "authHeader"
    ) { currentMode ->
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = if (currentMode == AuthMode.LOGIN) "Welcome back" else "Create Your Account",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = if (currentMode == AuthMode.LOGIN) {
                    "Best way to track your cycle and wellness"
                } else {
                    "Create an account or log in to explore about our app"
                },
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Normal),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun AuthTabSwitcher(
    mode: AuthMode,
    onModeChange: (AuthMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val tabs = AuthMode.entries

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFFBF1EE))
            .padding(4.dp)
    ) {
        val tabWidth = maxWidth / tabs.size
        val indicatorOffset by animateDpAsState(
            targetValue = tabWidth * mode.ordinal,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessMedium
            ),
            label = "tabIndicator"
        )

        // Sliding white pill behind the selected tab
        Box(
            modifier = Modifier
                .offset(x = indicatorOffset)
                .width(tabWidth)
                .fillMaxHeight()
                .shadow(2.dp, RoundedCornerShape(10.dp))
                .background(MaterialTheme.colorScheme.background, RoundedCornerShape(10.dp))
        )

        Row(modifier = Modifier.fillMaxSize()) {
            tabs.forEach { tab ->
                val selected = tab == mode
                val textColor by animateColorAsState(
                    targetValue = if (selected) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    animationSpec = tween(200),
                    label = "tabText"
                )

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(10.dp))
                        .selectable(
                            selected = selected,
                            role = Role.Tab,
                            onClick = { onModeChange(tab) }
                        )
                ) {
                    Text(
                        text = tab.label,
                        color = textColor,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
private fun LoginFields(
    state: AuthUiState,
    onAction: (AuthAction) -> Unit,
    onDone: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        AuthTextField(
            label = "Email",
            value = state.email,
            onValueChange = { onAction(AuthAction.EmailChanged(it)) },
            error = state.errors.email,
            enabled = !state.isLoading,
            keyboardType = KeyboardType.Email
        )

        AuthPasswordField(
            label = "Password",
            value = state.password,
            onValueChange = { onAction(AuthAction.PasswordChanged(it)) },
            isVisible = state.isPasswordVisible,
            onToggleVisibility = { onAction(AuthAction.TogglePasswordVisibility) },
            error = state.errors.password,
            enabled = !state.isLoading,
            imeAction = ImeAction.Done,
            keyboardActions = KeyboardActions(onDone = { onDone() })
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.toggleable(
                    value = state.rememberMe,
                    role = Role.Checkbox,
                    onValueChange = { onAction(AuthAction.RememberMeChanged(it)) }
                )
            ) {
                Checkbox(checked = state.rememberMe, onCheckedChange = null)
                Spacer(Modifier.width(8.dp))
                Text("Remember me", style = MaterialTheme.typography.bodySmall)
            }

            TextButton(onClick = { onAction(AuthAction.ForgotPasswordClicked) }) {
                Text("Forgot Password ?", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun RegisterFields(
    state: AuthUiState,
    onAction: (AuthAction) -> Unit,
    onDone: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            AuthTextField(
                label = "First Name",
                value = state.firstName,
                onValueChange = { onAction(AuthAction.FirstNameChanged(it)) },
                modifier = Modifier.weight(1f),
                error = state.errors.firstName,
                enabled = !state.isLoading,
                capitalization = KeyboardCapitalization.Words
            )
            AuthTextField(
                label = "Last Name",
                value = state.lastName,
                onValueChange = { onAction(AuthAction.LastNameChanged(it)) },
                modifier = Modifier.weight(1f),
                enabled = !state.isLoading,
                capitalization = KeyboardCapitalization.Words
            )
        }

        AuthTextField(
            label = "Email",
            value = state.email,
            onValueChange = { onAction(AuthAction.EmailChanged(it)) },
            error = state.errors.email,
            enabled = !state.isLoading,
            keyboardType = KeyboardType.Email
        )

        // The API stores age, not a date of birth
        AuthTextField(
            label = "Age",
            value = state.age,
            onValueChange = { onAction(AuthAction.AgeChanged(it)) },
            error = state.errors.age,
            enabled = !state.isLoading,
            keyboardType = KeyboardType.Number
        )

        AuthPasswordField(
            label = "Set Password",
            value = state.password,
            onValueChange = { onAction(AuthAction.PasswordChanged(it)) },
            isVisible = state.isPasswordVisible,
            onToggleVisibility = { onAction(AuthAction.TogglePasswordVisibility) },
            error = state.errors.password,
            enabled = !state.isLoading,
            imeAction = ImeAction.Done,
            keyboardActions = KeyboardActions(onDone = { onDone() })
        )

        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = state.termsAccepted,
                    onCheckedChange = { onAction(AuthAction.TermsChecked(it)) }
                )
                Text("I agree with the ", style = MaterialTheme.typography.bodySmall)
                Text(
                    text = "Terms of Conditions.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.clickable { onAction(AuthAction.TermsClicked) }
                )
            }
            AnimatedErrorText(
                message = state.errors.terms,
                modifier = Modifier.padding(start = 12.dp)
            )
        }
    }
}
