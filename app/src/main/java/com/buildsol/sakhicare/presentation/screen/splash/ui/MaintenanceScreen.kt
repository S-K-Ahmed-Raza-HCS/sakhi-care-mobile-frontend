package com.buildsol.sakhicare.presentation.screen.splash.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.buildsol.sakhicare.R
import com.sakhicare.core.ui.components.SakhiBody
import com.sakhicare.core.ui.components.SakhiHeading

@Composable
fun MaintenanceScreen(
    message: String = "",
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Image(
            painter = painterResource(R.drawable.under_construction),
            contentDescription = null
        )

        SakhiHeading(
            text = "Under Maintenance",
            modifier = Modifier.padding(top = 24.dp)
        )

        SakhiBody(
            text = message,
            modifier = Modifier.padding(top = 12.dp)
        )
    }
}