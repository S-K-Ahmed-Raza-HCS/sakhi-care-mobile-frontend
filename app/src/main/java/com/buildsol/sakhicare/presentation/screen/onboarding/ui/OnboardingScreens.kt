package com.buildsol.sakhicare.presentation.onboarding

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.buildsol.sakhicare.presentation.theme.Background
import com.buildsol.sakhicare.presentation.theme.DeepRose
import com.buildsol.sakhicare.presentation.theme.RosePink
import com.buildsol.sakhicare.presentation.theme.TextHint
import com.buildsol.sakhicare.presentation.theme.TextPrimary
import com.buildsol.sakhicare.presentation.theme.TextSecondary
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.ui.res.painterResource
import com.buildsol.sakhicare.R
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
        SelectionCard(
            icon = "",
            title = "For myself",
            description = "I want to track my cycle, symptoms, and daily wellness logs",
            selected = state.usage == OnboardingUsage.MYSELF,
            onClick = { onEvent(OnboardingEvent.UsageSelected(OnboardingUsage.MYSELF)) },
        )

        Spacer(Modifier.height(12.dp))

        SelectionCard(
            icon = "",
            title = "Helping a family member",
            description = "I am logging health data on behalf of a mother, sister, or daughter",
            selected = state.usage == OnboardingUsage.FAMILY_MEMBER,
            onClick = { onEvent(OnboardingEvent.UsageSelected(OnboardingUsage.FAMILY_MEMBER)) },
        )

        Spacer(Modifier.height(12.dp))

        SelectionCard(
            icon = "",
            title = "I have an Organization or Partner Code",
            description = "Joined through an NGO, employer, or local wellness program",
            selected = state.usage == OnboardingUsage.ORGANIZATION,
            onClick = { onEvent(OnboardingEvent.UsageSelected(OnboardingUsage.ORGANIZATION)) },
        )
    }
}

@Composable
fun FamilyRelationshipScreen(
    state: OnboardingUiState,
    onEvent: (OnboardingEvent) -> Unit,
) {
    DecorativeScreen {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
        ) {
            ScreenHeader(
                title = "Who are you logging for?",
                subtitle = "Select your relationship to personalize entry labels.\nNo separate medical profile will be created.",
                color = DeepRose,
            )

            Spacer(Modifier.height(30.dp))

            listOf(
                FamilyRelationship.MOM to ("👩" to "For my mom"),
                FamilyRelationship.SISTER to ("👯" to "For my sister"),
                FamilyRelationship.DAUGHTER to ("👧" to "For my daughter"),
                FamilyRelationship.SOMEONE_ELSE to ("💜" to "For someone else"),
            ).forEachIndexed { index, (relationship, iconAndTitle) ->
                RadioSelectionCard(
                    icon = iconAndTitle.first,
                    title = iconAndTitle.second,
                    selected = state.relationship == relationship,
                    onClick = {
                        onEvent(OnboardingEvent.RelationshipSelected(relationship))
                    },
                )
                if (index != 3) Spacer(Modifier.height(12.dp))
            }

            Spacer(Modifier.height(28.dp))

            Text(
                text = "🔒  Your logs remain private to your account.",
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
    DecorativeScreen {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
        ) {
            ScreenHeader(
                title = "Enter your organization\ncode",
                subtitle = "Joined through an NGO, employer, or local wellness\nprogram? Add the code they shared with you to\nunlock your program benefits.",
                color = DeepRose,
            )

            Spacer(Modifier.height(36.dp))

            Text(
                text = "Organization or partner code",
                style = MaterialTheme.typography.titleMedium,
                color = DeepRose,
            )

            Spacer(Modifier.height(10.dp))

            androidx.compose.material3.OutlinedTextField(
                value = state.organizationCode,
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
            )

            Spacer(Modifier.height(10.dp))

            Text(
                text = "Don’t have a code? Go back and choose another option.",
                style = MaterialTheme.typography.bodyMedium,
                color = DeepRose,
            )

            Spacer(Modifier.weight(1f))

            PrimaryButton(
                text = "Insert your organization code",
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
        title = "Let’s set your starting point",
        subtitle = "This helps Sakhi personalize your cycle calendar. You can\nedit these anytime.",
        bottom = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                PrimaryButton(
                    text = "Continue  →",
                    enabled = state.canContinue,
                    onClick = { onEvent(OnboardingEvent.Next) },
                )

                Spacer(Modifier.height(14.dp))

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
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
        )

        Spacer(Modifier.height(10.dp))

        androidx.compose.material3.OutlinedCard(
            onClick = { onEvent(OnboardingEvent.OpenDatePicker) },
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(22.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    painter = painterResource(R.drawable.sakhi_care_flower),
                    contentDescription = null,
                    tint = DeepRose,
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    text = state.lastPeriodStartMillis?.let(::formatDate) ?: "Select date",
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (state.lastPeriodStartMillis == null) TextHint else TextPrimary,
                )
            }
        }

        Spacer(Modifier.height(28.dp))

        LengthSelector(
            title = "Average cycle length",
            value = "${state.cycleLength} days",
            onMinus = { onEvent(OnboardingEvent.DecrementCycleLength) },
            onPlus = { onEvent(OnboardingEvent.IncrementCycleLength) },
        )

        Spacer(Modifier.height(24.dp))

        LengthSelector(
            title = "Average period length",
            value = "${state.periodLength} days",
            onMinus = { onEvent(OnboardingEvent.DecrementPeriodLength) },
            onPlus = { onEvent(OnboardingEvent.IncrementPeriodLength) },
        )

        Spacer(Modifier.height(24.dp))

        Text(
            text = "💡  Just an estimate — Sakhi adjusts as you log more.",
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
        bottom = {
            PrimaryButton(
                text = "Start My First Log",
                enabled = true,
                onClick = { onEvent(OnboardingEvent.Next) },
            )
        },
    ) {
        Spacer(Modifier.height(50.dp))

        Surface(
            modifier = Modifier.size(150.dp),
            shape = androidx.compose.foundation.shape.CircleShape,
            color = com.buildsol.sakhicare.presentation.theme.SurfaceVariant,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text("🌸", style = MaterialTheme.typography.displayLarge)
            }
        }

        Spacer(Modifier.height(44.dp))

        Text(
            text = "You’re all set.",
            style = MaterialTheme.typography.displayMedium,
            color = TextPrimary,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(18.dp))

        Text(
            text = "Let’s log your first entry — it takes 20 seconds.",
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
        bottom = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                PrimaryButton(
                    text = "Allow Notifications",
                    enabled = true,
                    onClick = { onEvent(OnboardingEvent.AllowNotifications) },
                )

                Spacer(Modifier.height(14.dp))

                Text(
                    text = "Not Now",
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextSecondary,
                    modifier = Modifier
                        .padding(12.dp)
                        .clickableCompat {
                            onEvent(OnboardingEvent.NotNowNotifications)
                        },
                )
            }
        },
    ) {
        Spacer(Modifier.height(28.dp))

        Surface(
            modifier = Modifier.size(150.dp),
            shape = androidx.compose.foundation.shape.CircleShape,
            color = com.buildsol.sakhicare.presentation.theme.SurfaceVariant,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(R.drawable.sakhi_care_flower),
                    contentDescription = null,
                    tint = DeepRose,
                    modifier = Modifier.size(72.dp),
                )
            }
        }

        Spacer(Modifier.height(42.dp))

        Text(
            text = "Never lose a day of data",
            style = MaterialTheme.typography.displayMedium,
            color = TextPrimary,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(18.dp))

        Text(
            text = "Turn on gentle daily reminders to log — you can turn these off anytime in Settings.",
            style = MaterialTheme.typography.bodyLarge,
            color = TextSecondary,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(34.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            color = com.buildsol.sakhicare.presentation.theme.SurfaceVariant,
        ) {
            Column(Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🌸", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.width(10.dp))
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

                Spacer(Modifier.height(8.dp))

                Text(
                    "“Time to log how you feel today”",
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
    bottom: @Composable () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 18.dp),
    ) {
        if (title != null) {
            Text(
                text = title,
                style = MaterialTheme.typography.displayMedium,
                color = TextPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(16.dp))
        }

        if (subtitle != null) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(34.dp))
        }

        content()

        Spacer(Modifier.weight(1f))
        bottom()
    }
}

@Composable
private fun DecorativeScreen(
    content: @Composable () -> Unit,
) {
    DecorativePinkBackground(
        modifier = Modifier.fillMaxSize(),
        content = content,
    )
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

    Spacer(Modifier.height(14.dp))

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
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
        )

        Spacer(Modifier.height(10.dp))

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            color = com.buildsol.sakhicare.presentation.theme.SurfaceVariant,
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f).padding(start = 10.dp),
                )

                CircleAction(text = "−", onClick = onMinus)
                Spacer(Modifier.width(10.dp))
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
    Surface(
        modifier = Modifier
            .size(56.dp)
            .clickableCompat(onClick),
        shape = androidx.compose.foundation.shape.CircleShape,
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

private fun Modifier.clickableCompat(onClick: () -> Unit): Modifier =
    this.then(
        Modifier.clickable(onClick = onClick)
    )
