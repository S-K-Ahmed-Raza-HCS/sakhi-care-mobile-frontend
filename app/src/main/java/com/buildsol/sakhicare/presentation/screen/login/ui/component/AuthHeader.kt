package com.buildsol.sakhicare.presentation.screen.login.ui.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.buildsol.sakhicare.presentation.screen.login.ui.AuthMode

@Composable
fun AuthHeader(
    mode: AuthMode,
    @DrawableRes logo: Int
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(logo),
            contentDescription = "Sakhi Care",
            modifier = Modifier
                .size(76.dp),
            contentScale = ContentScale.Fit
        )

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = when (mode) {
                AuthMode.LOGIN -> "Log in"
                AuthMode.REGISTER -> "Register an account"
                AuthMode.FORGOT_PASSWORD -> "Forgot your password?"
            },
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = when (mode) {
                AuthMode.LOGIN ->
                    "New to Sakhi? Register an account."

                AuthMode.REGISTER ->
                    "Already have a Sakhi account? Log in."

                AuthMode.FORGOT_PASSWORD ->
                    "Enter your email address and we'll send you a link to reset your password."
            },
            modifier = Modifier.widthIn(max = 420.dp),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
