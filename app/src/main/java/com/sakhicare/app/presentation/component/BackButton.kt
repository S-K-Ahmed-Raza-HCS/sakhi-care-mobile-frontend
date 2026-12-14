package com.sakhicare.app.presentation.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.sakhicare.app.R

@Composable
fun BackButton(
    modifier:Modifier = Modifier,
    onBack : () -> Unit
){
    Icon(
        modifier = modifier.clickable { onBack() }
            .size(24.dp),
        painter = painterResource(R.drawable.ic_back),
        contentDescription = null
    )
}
