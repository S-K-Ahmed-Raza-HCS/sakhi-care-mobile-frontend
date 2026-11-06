package com.buildsol.sakhicare.presentation.screen.auth.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.buildsol.sakhicare.presentation.screen.auth.otp.OTP_LENGTH
import com.buildsol.sakhicare.presentation.screen.auth.otp.OtpUiState
import kotlinx.coroutines.delay

@Composable
fun OtpDialog(
    email: String,
    state: OtpUiState,
    onCodeChange: (String) -> Unit,
    onVerify: () -> Unit,
    onResend: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { if (!state.isVerifying) onDismiss() },
        properties = DialogProperties(dismissOnClickOutside = false),
        title = { Text("Verify your email") },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Enter the $OTP_LENGTH-digit code we sent to $email",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                OtpInput(
                    code = state.code,
                    onCodeChange = onCodeChange,
                    isError = state.error != null,
                    enabled = !state.isVerifying && !state.requiresNewCode
                )

                AnimatedErrorText(message = state.error)

                AnimatedContent(
                    targetState = state.resendSeconds > 0,
                    transitionSpec = { fadeIn(tween(150)) togetherWith fadeOut(tween(150)) },
                    label = "otpResend"
                ) { counting ->
                    if (counting) {
                        Text(
                            text = "Resend code in ${formatCountdown(state.resendSeconds)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        TextButton(
                            onClick = onResend,
                            enabled = !state.isResending && !state.isVerifying
                        ) {
                            Text(if (state.isResending) "Sending..." else "Resend code")
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onVerify, enabled = state.canVerify) {
                AnimatedContent(
                    targetState = state.isVerifying,
                    transitionSpec = { fadeIn(tween(150)) togetherWith fadeOut(tween(150)) },
                    label = "otpVerifyContent"
                ) { verifying ->
                    if (verifying) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = LocalContentColor.current
                        )
                    } else {
                        Text("Verify")
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !state.isVerifying) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun OtpInput(
    code: String,
    onCodeChange: (String) -> Unit,
    isError: Boolean,
    enabled: Boolean
) {
    val focusRequester = remember { FocusRequester() }

    // Focus on open, and again whenever typing becomes possible (after a failed verify or a resend)
    LaunchedEffect(enabled) {
        if (enabled) {
            delay(150)
            runCatching { focusRequester.requestFocus() }
        }
    }

    BasicTextField(
        value = code,
        onValueChange = onCodeChange,
        enabled = enabled,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        cursorBrush = SolidColor(Color.Transparent),
        modifier = Modifier.focusRequester(focusRequester),
        decorationBox = { innerTextField ->
            // The real field is kept invisible. The boxes below are what the user sees.
            Box(modifier = Modifier
                .size(1.dp)
                .alpha(0f)) {
                innerTextField()
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    enabled = enabled
                ) { runCatching { focusRequester.requestFocus() } }
            ) {
                repeat(OTP_LENGTH) { index ->
                    OtpBox(
                        char = code.getOrNull(index),
                        isFocused = enabled && index == code.length.coerceAtMost(OTP_LENGTH - 1),
                        isError = isError
                    )
                }
            }
        }
    )
}

@Composable
private fun OtpBox(
    char: Char?,
    isFocused: Boolean,
    isError: Boolean
) {
    val colors = MaterialTheme.colorScheme

    val borderColor by animateColorAsState(
        targetValue = when {
            isError -> colors.error
            isFocused -> colors.primary
            else -> colors.outlineVariant
        },
        animationSpec = tween(200),
        label = "otpBorder"
    )
    val containerColor by animateColorAsState(
        targetValue = if (char != null) colors.primaryContainer.copy(alpha = 0.35f) else colors.surfaceContainer,
        animationSpec = tween(200),
        label = "otpContainer"
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(width = 52.dp, height = 60.dp)
            .background(containerColor, RoundedCornerShape(12.dp))
            .border(
                border = BorderStroke(if (isFocused || isError) 2.dp else 1.dp, borderColor),
                shape = RoundedCornerShape(12.dp)
            )
    ) {
        AnimatedContent(
            targetState = char,
            transitionSpec = {
                (fadeIn(tween(120)) + scaleIn(tween(120), initialScale = 0.6f)) togetherWith
                    fadeOut(tween(80))
            },
            label = "otpDigit"
        ) { digit ->
            Text(
                text = digit?.toString().orEmpty(),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

private fun formatCountdown(totalSeconds: Int): String =
    "%d:%02d".format(totalSeconds / 60, totalSeconds % 60)
