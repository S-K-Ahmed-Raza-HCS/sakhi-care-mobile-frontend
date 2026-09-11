package com.buildsol.sakhicare.presentation.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.Extras

val Shapes = Shapes(

    extraSmall = RoundedCornerShape(4.dp),

    small = RoundedCornerShape(10.dp),

    medium = RoundedCornerShape(16.dp),

    large = RoundedCornerShape(24.dp),

    extraLarge = RoundedCornerShape(32.dp)
)

data object IconSize{
    val small: Dp = 25.dp
    val medium: Dp = 35.dp
    val large: Dp = 40.dp
    val extraLarge: Dp = 55.dp
}