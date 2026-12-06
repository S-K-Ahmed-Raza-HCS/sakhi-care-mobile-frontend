package com.buildsol.sakhicare.presentation.screen.auth.forgot

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.buildsol.sakhicare.presentation.component.BackButton
import com.buildsol.sakhicare.presentation.screen.auth.components.AnimatedErrorText
import com.buildsol.sakhicare.presentation.screen.auth.components.AuthPasswordField
import com.buildsol.sakhicare.presentation.screen.auth.components.AuthPrimaryButton
import com.buildsol.sakhicare.presentation.screen.auth.components.AuthTextField
import com.buildsol.sakhicare.presentation.screen.auth.components.OtpDialog

private const val ANIM_MS = 320

@Composable
fun ForgotPasswordRoot(
    viewModel: ForgotPasswordViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                ForgotPasswordEvent.NavigateBack -> onNavigateBack()
            }
        }
    }

    ForgotPasswordScreen(
        uiState = uiState,
        onAction = viewModel::onAction,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForgotPasswordScreen(
    uiState: ForgotPasswordUiState,
    onAction: (ForgotPasswordAction) -> Unit,
    modifier: Modifier = Modifier
) {
    var title by remember { mutableStateOf("Forgot Password?") }
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    BackButton(
                        modifier = Modifier
                            .size(34.dp)
                            .padding(start = 10.dp),
                        onBack = { onAction(ForgotPasswordAction.BackClicked) }
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { paddingValues ->
        AnimatedContent(
            targetState = uiState.step,
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            transitionSpec = {
                (slideInHorizontally(tween(ANIM_MS)) { it / 4 } + fadeIn(tween(ANIM_MS))) togetherWith
                    (slideOutHorizontally(tween(ANIM_MS)) { -it / 4 } + fadeOut(tween(ANIM_MS / 2)))
            },
            label = "forgotStep"
        ) { step ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                when (step) {
                    ForgotStep.EMAIL -> {
                        title = "Forgot Password?"
                        EmailStep(uiState, onAction)
                    }
                    ForgotStep.NEW_PASSWORD -> {
                        title = "Set a new password"
                        PasswordStep(uiState, onAction)
                    }
                    ForgotStep.SUCCESS -> SuccessStep(onAction)
                }
            }
        }
    }

    if (uiState.otp.isVisible) {
        OtpDialog(
            email = uiState.email,
            state = uiState.otp,
            onCodeChange = { onAction(ForgotPasswordAction.OtpCodeChanged(it)) },
            onVerify = { onAction(ForgotPasswordAction.OtpVerifyClicked) },
            onResend = { onAction(ForgotPasswordAction.OtpResendClicked) },
            onDismiss = { onAction(ForgotPasswordAction.OtpDismissed) }
        )
    }
}

@Composable
private fun StepHeader(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
//        Text(
//            text = title,
//            style = MaterialTheme.typography.headlineMedium,
//            fontWeight = FontWeight.Bold
//        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun EmailStep(
    state: ForgotPasswordUiState,
    onAction: (ForgotPasswordAction) -> Unit
) {
    val focusManager = LocalFocusManager.current
    val send = {
        focusManager.clearFocus()
        onAction(ForgotPasswordAction.SendCodeClicked)
    }

    StepHeader(
        title = "Forgot Password?",
        subtitle = "Enter the email linked to your account and we'll send you a 4-digit code."
    )

    AuthTextField(
        label = "Email",
        value = state.email,
        onValueChange = { onAction(ForgotPasswordAction.EmailChanged(it)) },
        error = state.emailError,
        enabled = !state.isLoading,
        keyboardType = KeyboardType.Email,
        imeAction = ImeAction.Done,
        keyboardActions = KeyboardActions(onDone = { send() })
    )

    AnimatedErrorText(message = state.formError)

    AuthPrimaryButton(
        text = "Send Code",
        onClick = send,
        isLoading = state.isLoading
    )
}

@Composable
private fun PasswordStep(
    state: ForgotPasswordUiState,
    onAction: (ForgotPasswordAction) -> Unit
) {
    val focusManager = LocalFocusManager.current
    val reset = {
        focusManager.clearFocus()
        onAction(ForgotPasswordAction.ResetPasswordClicked)
    }

    StepHeader(
        title = "Set a new password",
        subtitle = "Your email is verified. Choose a new password for your account."
    )

    AuthPasswordField(
        label = "New Password",
        value = state.newPassword,
        onValueChange = { onAction(ForgotPasswordAction.NewPasswordChanged(it)) },
        isVisible = state.isPasswordVisible,
        onToggleVisibility = { onAction(ForgotPasswordAction.TogglePasswordVisibility) },
        error = state.passwordError,
        enabled = !state.isLoading
    )

    AuthPasswordField(
        label = "Confirm Password",
        value = state.confirmPassword,
        onValueChange = { onAction(ForgotPasswordAction.ConfirmPasswordChanged(it)) },
        isVisible = state.isPasswordVisible,
        onToggleVisibility = { onAction(ForgotPasswordAction.TogglePasswordVisibility) },
        error = state.confirmError,
        enabled = !state.isLoading,
        imeAction = ImeAction.Done,
        keyboardActions = KeyboardActions(onDone = { reset() })
    )

    AnimatedErrorText(message = state.formError)

    AuthPrimaryButton(
        text = "Reset Password",
        onClick = reset,
        isLoading = state.isLoading
    )
}

@Composable
private fun SuccessStep(onAction: (ForgotPasswordAction) -> Unit) {
    val scale = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        scale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        )
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(Modifier.height(32.dp))

        Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .size(88.dp)
                .graphicsLayer {
                    scaleX = scale.value
                    scaleY = scale.value
                }
        )

        Text(
            text = "Password updated",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "You have been logged out of all devices. Log in with your new password.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(8.dp))

        AuthPrimaryButton(
            text = "Back to login",
            onClick = { onAction(ForgotPasswordAction.BackClicked) },
            isLoading = false
        )
    }
}
