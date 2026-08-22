package com.buildsol.sakhicare.presentation.screen.login.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.buildsol.sakhicare.R
import com.buildsol.sakhicare.presentation.screen.login.ui.component.AuthHeader
import com.buildsol.sakhicare.presentation.screen.login.ui.component.AuthMode
import com.buildsol.sakhicare.presentation.screen.login.ui.component.EmailAuthContent
import com.buildsol.sakhicare.presentation.screen.login.ui.component.ForgotPasswordContent
import com.buildsol.sakhicare.presentation.screen.login.ui.component.SecondaryAuthAction
import com.buildsol.sakhicare.presentation.screen.login.ui.component.SocialLoginSection
import com.buildsol.sakhicare.presentation.theme.SakhiCareTheme

@Composable
fun AuthScreen(
    mode: AuthMode,
    modifier: Modifier = Modifier,
    logo: Int = R.drawable.sakhi_care_flower,
    googleIcon: Int = R.drawable.sakhi_care_flower,
    appleIcon: Int = R.drawable.sakhi_care_flower,
    onGoogleClick: () -> Unit = {},
    onAppleClick: () -> Unit = {},
    onPrimaryClick: () -> Unit = {},
    onSecondaryClick: () -> Unit = {}
) {
    val scrollState = rememberScrollState()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AuthHeader(
                mode = mode,
                logo = logo
            )

            Spacer(modifier = Modifier.height(32.dp))

            when (mode) {
                AuthMode.LOGIN,
                AuthMode.REGISTER -> {
                    SocialLoginSection(
                        googleIcon = googleIcon,
                        appleIcon = appleIcon,
                        onGoogleClick = onGoogleClick,
                        onAppleClick = onAppleClick
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = "or",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    EmailAuthContent(
                        mode = mode,
                        onPrimaryClick = onPrimaryClick
                    )
                }

                AuthMode.FORGOT_PASSWORD -> {
                    ForgotPasswordContent(
                        onPrimaryClick = onPrimaryClick
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            SecondaryAuthAction(
                mode = mode,
                onClick = onSecondaryClick
            )
        }
    }
}










@Preview(
    showBackground = true,
    widthDp = 390,
    heightDp = 844
)
@Composable
private fun LoginPreview() {
    SakhiCareTheme {
        AuthScreen(
            mode = AuthMode.LOGIN
        )
    }
}

@Preview(
    showBackground = true,
    widthDp = 844,
    heightDp = 390
)
@Composable
private fun LoginLandscapePreview() {
    SakhiCareTheme {
        AuthScreen(
            mode = AuthMode.FORGOT_PASSWORD
        )
    }
}