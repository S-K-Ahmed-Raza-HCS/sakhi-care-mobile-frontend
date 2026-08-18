package com.buildsol.sakhicare.presentation.screen.onboarding.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.buildsol.sakhicare.R
import com.buildsol.sakhicare.presentation.onboarding.OnboardingContent
import com.buildsol.sakhicare.presentation.onboarding.OnboardingDimens
import com.buildsol.sakhicare.presentation.onboarding.OnboardingEvent
import com.buildsol.sakhicare.presentation.onboarding.OnboardingUiState
import com.buildsol.sakhicare.presentation.theme.Background
import com.buildsol.sakhicare.presentation.theme.DeepRose
import com.buildsol.sakhicare.presentation.theme.RosePink
import com.buildsol.sakhicare.presentation.theme.SurfaceVariant
import com.buildsol.sakhicare.presentation.theme.TextHint
import com.buildsol.sakhicare.presentation.theme.TextPrimary
import com.buildsol.sakhicare.presentation.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun UsageScreen(
    state: OnboardingUiState,
    onEvent: (OnboardingEvent) -> Unit,
) {
    StandardScreen(
        title = "How would you like to\nuse Sakhi today?",
        subtitle = "Select an option to personalize your cycle and\nwellness experience.",
        bottom = {
            PrimaryButton(
                text = "Next",
                enabled = state.canContinue,
                onClick = { onEvent(OnboardingEvent.Next) },
            )
        },
    ) {
        // Driven by OnboardingContent.usageOptions — adding a new usage type
        // never requires touching this screen again.
        OnboardingContent.usageOptions.forEachIndexed { index, option ->
            SelectionCard(
                icon = painterResource(option.iconRes),
                title = option.title,
                description = option.description,
                selected = state.usage == option.usage,
                onClick = { onEvent(OnboardingEvent.UsageSelected(option.usage)) },
            )

            if (index != OnboardingContent.usageOptions.lastIndex) {
                Spacer(Modifier.height(OnboardingDimens.CardSpacing))
            }
        }
    }
}

@Composable
fun FamilyRelationshipScreen(
    state: OnboardingUiState,
    onEvent: (OnboardingEvent) -> Unit,
) {
    Box(modifier = Modifier.fillMaxSize()) {
        DecorativeAccents(modifier = Modifier.fillMaxSize())

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(OnboardingDimens.ScreenPaddingHorizontal),
        ) {
            ScreenHeader(
                title = "Who are you logging for?",
                subtitle = "Select your relationship to personalize entry labels.\nNo separate medical profile will be created.",
                color = DeepRose,
            )

            Spacer(Modifier.height(OnboardingDimens.SpacingXl))

            OnboardingContent.relationshipOptions.forEachIndexed { index, option ->
                RadioSelectionCard(
                    icon = painterResource(option.iconRes),
                    title = option.title,
                    selected = state.relationship == option.relationship,
                    onClick = {
                        onEvent(OnboardingEvent.RelationshipSelected(option.relationship))
                    },
                )

                if (index != OnboardingContent.relationshipOptions.lastIndex) {
                    Spacer(Modifier.height(OnboardingDimens.CardSpacing))
                }
            }

            Spacer(Modifier.height(OnboardingDimens.SpacingLg))

            Text(
                text = "\uD83D\uDD12  Your logs remain private to your account.",
                style = MaterialTheme.typography.bodyMedium,
                color = DeepRose,
            )

            Spacer(Modifier.weight(1f))

            PrimaryButton(
                text = "Continue",
                enabled = state.canContinue,
                onClick = { onEvent(OnboardingEvent.Next) },
            )
        }
    }
}

@Composable
fun OrganizationCodeScreen(
    state: OnboardingUiState,
    onEvent: (OnboardingEvent) -> Unit,
) {
    Box(modifier = Modifier.fillMaxSize()) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(OnboardingDimens.ScreenPaddingHorizontal),
        ) {
            ScreenHeader(
                title = "Enter your organization\ncode",
                subtitle = "Joined through an NGO, employer, or local wellness program? Add the code they shared with you to unlock your program benefits.",
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(Modifier.height(OnboardingDimens.SpacingXxl - OnboardingDimens.SpacingXs))

            Text(
                text = "Organization or partner code",
                style = MaterialTheme.typography.titleMedium,
            )

            Spacer(Modifier.height(OnboardingDimens.SpacingSm))

            OutlinedTextField(
                value = state.organizationCode,
                textStyle = MaterialTheme.typography.titleLarge,
                onValueChange = {
                    onEvent(OnboardingEvent.OrganizationCodeChanged(it.uppercase()))
                },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text(
                        "SAKHI-XXXX",
                        style = MaterialTheme.typography.titleLarge,
                        color = DeepRose.copy(alpha = .55f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                },
                singleLine = true,
                shape = MaterialTheme.shapes.large,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = DeepRose
                )
            )

            Spacer(Modifier.height(OnboardingDimens.SpacingSm))

            Text(
                text = "Don\u2019t have a code? Go back and choose another option.",
                style = MaterialTheme.typography.bodyMedium,
                color = DeepRose,
            )

            Spacer(Modifier.weight(1f))

            PrimaryButton(
                text = "Insert Code",
                enabled = state.canContinue,
                onClick = { onEvent(OnboardingEvent.Next) },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StartingPointScreen(
    state: OnboardingUiState,
    onEvent: (OnboardingEvent) -> Unit,
) {
    StandardScreen(
        title = "Let\u2019s set your starting point",
        subtitle = "This helps Sakhi personalize your cycle calendar. You can edit these anytime.",
        bottom = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                PrimaryButton(
                    text = "Continue  \u2192",
                    enabled = state.canContinue,
                    onClick = { onEvent(OnboardingEvent.Next) },
                )

                Spacer(Modifier.height(OnboardingDimens.SpacingMd))

                Text(
                    text = "Skip for now (use ${state.cycleLength}/${state.periodLength})",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                )
            }
        },
    ) {
        Text(
            text = "Last period start date *",
            style = MaterialTheme.typography.titleSmall,
            color = TextPrimary,
        )

        Spacer(Modifier.height(OnboardingDimens.SpacingSm))

        OutlinedCard(
            onClick = { onEvent(OnboardingEvent.OpenDatePicker) },
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(OnboardingDimens.SpacingLg - 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    painter = painterResource(R.drawable.sakhi_care_flower),
                    contentDescription = null,
                    tint = DeepRose,
                    modifier = Modifier.
                        size(25.dp)
                )
                Spacer(Modifier.width(OnboardingDimens.CardSpacing))
                Text(
                    text = state.lastPeriodStartMillis?.let(::formatDate) ?: "Select date",
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (state.lastPeriodStartMillis == null) TextHint else TextPrimary,
                )
            }
        }

        Spacer(Modifier.height(OnboardingDimens.SpacingLg))

        LengthSelector(
            title = "Average cycle length",
            value = "${state.cycleLength} days",
            onMinus = { onEvent(OnboardingEvent.DecrementCycleLength) },
            onPlus = { onEvent(OnboardingEvent.IncrementCycleLength) },
        )

        Spacer(Modifier.height(OnboardingDimens.SpacingLg))

        LengthSelector(
            title = "Average period length",
            value = "${state.periodLength} days",
            onMinus = { onEvent(OnboardingEvent.DecrementPeriodLength) },
            onPlus = { onEvent(OnboardingEvent.IncrementPeriodLength) },
        )

        Spacer(Modifier.height(OnboardingDimens.SpacingLg))

        Text(
            text = "\uD83D\uDCA1  Just an estimate \u2014 Sakhi adjusts as you log more.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
        )
    }

    if (state.isDatePickerOpen) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = state.lastPeriodStartMillis
        )

        DatePickerDialog(
            onDismissRequest = { onEvent(OnboardingEvent.CloseDatePicker) },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let {
                            onEvent(OnboardingEvent.LastPeriodDateSelected(it))
                        }
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { onEvent(OnboardingEvent.CloseDatePicker) }
                ) {
                    Text("Cancel")
                }
            },
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
fun AllSetScreen(
    onEvent: (OnboardingEvent) -> Unit,
) {
    StandardScreen(
        centerContent = true,
        bottom = {
            PrimaryButton(
                text = "Start My First Log",
                enabled = true,
                onClick = { onEvent(OnboardingEvent.Next) },
            )
        },
    ) {
        Spacer(Modifier.height(OnboardingDimens.SpacingXxl + OnboardingDimens.SpacingXs))

        Surface(
            modifier = Modifier.size(OnboardingDimens.HeroIconCircleSize),
            shape = CircleShape,
            color = SurfaceVariant,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text("\uD83C\uDF38", style = MaterialTheme.typography.displayLarge)
            }
        }

        Spacer(Modifier.height(OnboardingDimens.SpacingXxl))

        Text(
            text = "You\u2019re all set.",
            style = MaterialTheme.typography.displayMedium,
            color = TextPrimary,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(OnboardingDimens.SpacingSm + OnboardingDimens.SpacingXs))

        Text(
            text = "Let\u2019s log your first entry \u2014 it takes 20 seconds.",
            style = MaterialTheme.typography.bodyLarge,
            color = TextSecondary,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
fun NotificationScreen(
    state: OnboardingUiState,
    onEvent: (OnboardingEvent) -> Unit,
) {
    StandardScreen(
        centerContent = true,
        bottom = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                PrimaryButton(
                    text = "Allow Notifications",
                    enabled = true,
                    onClick = { onEvent(OnboardingEvent.AllowNotifications) },
                )

                Spacer(Modifier.height(OnboardingDimens.SpacingMd))

                Text(
                    text = "Not Now",
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextSecondary,
                    modifier = Modifier
                        .padding(12.dp)
                        .clickable { onEvent(OnboardingEvent.NotNowNotifications) },
                )
            }
        },
    ) {
        Spacer(Modifier.height(OnboardingDimens.SpacingLg + OnboardingDimens.SpacingXs))

        Surface(
            modifier = Modifier.size(OnboardingDimens.HeroIconCircleSize),
            shape = CircleShape,
            color = SurfaceVariant,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(R.drawable.sakhi_care_flower),
                    contentDescription = null,
                    tint = DeepRose,
                    modifier = Modifier.size(OnboardingDimens.HeroIconSize),
                )
            }
        }

        Spacer(Modifier.height(OnboardingDimens.SpacingXxl - 2.dp))

        Text(
            text = "Never lose a day of data",
            style = MaterialTheme.typography.displayMedium,
            color = TextPrimary,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(OnboardingDimens.SpacingLg - OnboardingDimens.SpacingXs))

        Text(
            text = "Turn on gentle daily reminders to log \u2014 you can turn these off anytime in Settings.",
            style = MaterialTheme.typography.bodyLarge,
            color = TextSecondary,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(OnboardingDimens.SpacingXl))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            color = SurfaceVariant,
        ) {
            Column(Modifier.padding(OnboardingDimens.SpacingLg - OnboardingDimens.SpacingXs)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("\uD83C\uDF38", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.width(OnboardingDimens.SpacingSm))
                    Text(
                        "Daily Check-in",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        "7:00 PM",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                    )
                }

                Spacer(Modifier.height(OnboardingDimens.SpacingXs + OnboardingDimens.SpacingXs))

                Text(
                    "\u201CTime to log how you feel today\u201D",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                )
            }
        }
    }
}

@Composable
private fun StandardScreen(
    title: String? = null,
    subtitle: String? = null,
    centerContent: Boolean = false,
    bottom: @Composable () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                horizontal = OnboardingDimens.ScreenPaddingHorizontal,
                vertical = OnboardingDimens.ScreenPaddingVertical,
            ),
        // Hero-style screens (icon + headline, no form fields) read better centered;
        // form screens keep their natural start alignment. Callers opt in explicitly
        // via `centerContent` rather than this being inferred implicitly.
        horizontalAlignment = if (centerContent) Alignment.CenterHorizontally else Alignment.Start,
    ) {
        if (title != null) {
            Text(
                text = title,
                style = MaterialTheme.typography.displayMedium,
                color = TextPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(OnboardingDimens.SpacingMd + 2.dp))
        }

        if (subtitle != null) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(OnboardingDimens.SpacingXl))
        }

        content()

        Spacer(Modifier.weight(1f))
        bottom()
    }
}

@Composable
private fun ScreenHeader(
    title: String,
    subtitle: String,
    color: Color,
) {
    Text(
        text = title,
        style = MaterialTheme.typography.displayMedium,
        color = color,
    )

    Spacer(Modifier.height(OnboardingDimens.SpacingMd))

    Text(
        text = subtitle,
        style = MaterialTheme.typography.bodyLarge,
        color = color.copy(alpha = .85f),
    )
}

@Composable
private fun LengthSelector(
    title: String,
    value: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = TextPrimary,
        )

        Spacer(Modifier.height(OnboardingDimens.SpacingSm))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            color = SurfaceVariant,
        ) {
            Row(
                modifier = Modifier.padding(OnboardingDimens.CardSpacing),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = OnboardingDimens.SpacingSm),
                )

                CircleAction(text = "\u2212", onClick = onMinus)
                Spacer(Modifier.width(OnboardingDimens.SpacingSm))
                CircleAction(text = "+", onClick = onPlus)
            }
        }
    }
}

@Composable
private fun CircleAction(
    text: String,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) OnboardingDimens.PressedScale else 1f,
        animationSpec = OnboardingDimens.PressSpring,
        label = "circleActionScale",
    )

    Surface(
        modifier = Modifier
            .size(36.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            ),
        shape = CircleShape,
        color = Background,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = text,
                style = MaterialTheme.typography.headlineMedium,
                color = RosePink,
            )
        }
    }
}

private fun formatDate(millis: Long): String =
    SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(millis))