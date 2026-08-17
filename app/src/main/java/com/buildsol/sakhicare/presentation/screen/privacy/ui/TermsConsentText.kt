package com.buildsol.sakhicare.presentation.screen.privacy.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle

@Composable
fun TermsConsentText(
    modifier: Modifier = Modifier
) {
    val pink = MaterialTheme.colorScheme.primary

    val text = buildAnnotatedString {
        append("I agree to Sakhi's ")

        withStyle(
            SpanStyle(
                color = pink,
                fontWeight = FontWeight.Medium
            )
        ) {
            append("Privacy Policy")
        }

        append(" and ")

        withStyle(
            SpanStyle(
                color = pink,
                fontWeight = FontWeight.Medium
            )
        ) {
            append("Terms of Use")
        }

        append(".")
    }

    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onBackground,
        lineHeight = MaterialTheme.typography.bodyMedium.lineHeight,
        modifier = modifier
    )
}
