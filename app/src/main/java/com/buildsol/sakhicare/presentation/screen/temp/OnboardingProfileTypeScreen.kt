package com.buildsol.sakhicare.presentation.screen.temp

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.buildsol.sakhicare.presentation.component.SakhiHeading
import com.buildsol.sakhicare.presentation.component.SakhiText
import com.buildsol.sakhicare.presentation.screen.onboarding.component.SakhiOnboardingTopBar
import com.sakhicare.core.ui.components.SakhiOptionListCard


enum class SakhiProfileType {
    Myself,
    FamilyMember,
    OrganisationCode,
}

@Composable
@Preview
fun OnboardingProfileTypeScreen(
    onBackClick: () -> Unit = {},
    onProfileTypeSelected: (SakhiProfileType) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    // Selecting a card here navigates on to the next step immediately (matches the
    // reference design, where these rows behave like navigation entries, not a form
    // you fill in and then submit with a separate button).
    var selected by remember { mutableStateOf<SakhiProfileType?>(null) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp),
        ) {
            SakhiOnboardingTopBar(
                stepCount = 4,
                currentStep = 0,
                onBackClick = onBackClick,
                modifier = Modifier.padding(top = 12.dp),
            )

            SakhiHeading(
                text = "How would you like to use Sakhi today?",
                modifier = Modifier.padding(top = 24.dp),
            )

            SakhiText(
                text = "Pick one to personalise your care and wellness experience.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 6.dp),
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(top = 24.dp),
            ) {
                SakhiOptionListCard(
                    icon = Icons.Filled.Person,
                    title = "Just for myself",
                    subtitle = "Track my cycle, symptoms and daily wellbeing.",
                    selected = selected == SakhiProfileType.Myself,
                    onClick = {
                        selected = SakhiProfileType.Myself
                        onProfileTypeSelected(SakhiProfileType.Myself)
                    },
                )

                SakhiOptionListCard(
                    icon = Icons.Filled.Groups,
                    title = "Helping a family member",
                    subtitle = "Log health details on behalf of a mother, sister or daughter.",
                    selected = selected == SakhiProfileType.FamilyMember,
                    onClick = {
                        selected = SakhiProfileType.FamilyMember
                        onProfileTypeSelected(SakhiProfileType.FamilyMember)
                    },
                )

                SakhiOptionListCard(
                    icon = Icons.Filled.Shield,
                    title = "Organisation or partner code",
                    subtitle = "Joining through an NGO, employer or rural wellness partner.",
                    selected = selected == SakhiProfileType.OrganisationCode,
                    onClick = {
                        selected = SakhiProfileType.OrganisationCode
                        onProfileTypeSelected(SakhiProfileType.OrganisationCode)
                    },
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            SakhiText(
                text = "You can add or switch profiles anytime from settings.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
            )
        }
    }
}
