package com.buildsol.sakhicare.presentation.onboarding

import androidx.annotation.DrawableRes
import com.buildsol.sakhicare.R

/**
 * Content model for a single "usage type" card on the UsageScreen.
 * Adding a new OnboardingUsage value only requires adding an entry to
 * [OnboardingContent.usageOptions] below — UsageScreen itself needs no changes.
 */
data class UsageOption(
    val usage: OnboardingUsage,
    @param:DrawableRes val iconRes: Int,
    val title: String,
    val description: String,
)

/**
 * Content model for a single relationship card on the FamilyRelationshipScreen.
 */
data class RelationshipOption(
    val relationship: FamilyRelationship,
    @param:DrawableRes val iconRes: Int,
    val title: String,
)

/**
 * TODO: the drawable ids below are placeholders. Add matching vector assets under
 * res/drawable (e.g. via Image Asset / Vector Asset Studio) using these exact names,
 * or rename these references to whichever icons already exist in the project.
 */
object OnboardingContent {

    val usageOptions: List<UsageOption> = listOf(
        UsageOption(
            usage = OnboardingUsage.MYSELF,
            iconRes = R.drawable.sakhi_care_flower,
            title = "For myself",
            description = "I want to track my cycle, symptoms, and daily wellness logs",
        ),
        UsageOption(
            usage = OnboardingUsage.FAMILY_MEMBER,
            iconRes = R.drawable.sakhi_care_flower,
            title = "Helping a family member",
            description = "I am logging health data on behalf of a mother, sister, or daughter",
        ),
        UsageOption(
            usage = OnboardingUsage.ORGANIZATION,
            iconRes = R.drawable.sakhi_care_flower,
            title = "I have an Organization or Partner Code",
            description = "Joined through an NGO, employer, or local wellness program",
        ),
    )

    val relationshipOptions: List<RelationshipOption> = listOf(
        RelationshipOption(
            relationship = FamilyRelationship.MOM,
            iconRes = R.drawable.sakhi_care_flower,
            title = "For my mom",
        ),
        RelationshipOption(
            relationship = FamilyRelationship.SISTER,
            iconRes = R.drawable.sakhi_care_flower,
            title = "For my sister",
        ),
        RelationshipOption(
            relationship = FamilyRelationship.DAUGHTER,
            iconRes = R.drawable.sakhi_care_flower,
            title = "For my daughter",
        ),
        RelationshipOption(
            relationship = FamilyRelationship.SOMEONE_ELSE,
            iconRes = R.drawable.sakhi_care_flower,
            title = "For someone else",
        ),
    )
}
