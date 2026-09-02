package com.buildsol.sakhicare.presentation.screen.estimatedFertileDays.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.buildsol.sakhicare.presentation.theme.iconSizes

/**
 * Row of dots that fill in as [position] (0f..1f) advances.
 *
 * Fixes vs. the original:
 * - [modifier] was being applied to every individual dot instead of the row
 *   itself — a modifier param should configure the composable's own root
 *   layout, not fan out to its children. It now sizes/positions the [Row].
 * - `CircleShape` was imported but never applied, so dots rendered as
 *   squares. Now `.clip(CircleShape)` is actually used.
 * - Dots now have spacing between them (`Arrangement.spacedBy`).
 * - Dot size and colors are now open for the caller to configure
 *   ([dotSize], [activeColor], [inactiveColor]) instead of being hardcoded,
 *   so this stays reusable elsewhere without editing this file.
 */
@Composable
fun DotLoader(
    position: Float,
    modifier: Modifier = Modifier,
    dotSize: Dp = MaterialTheme.iconSizes.medium,
    activeColor: Color = MaterialTheme.colorScheme.primary,
    inactiveColor: Color = MaterialTheme.colorScheme.secondary,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        dotList.forEach { dot ->
            Box(
                modifier = Modifier
                    .size(dotSize)
                    .clip(CircleShape)
                    .background(if (position >= dot.position) activeColor else inactiveColor),
            )
        }
    }
}

data class Dots(
    val id: Int,
    val position: Float,
)

private val dotList: List<Dots> = listOf(
    Dots(id = 0, position = 0.1f),
    Dots(id = 1, position = 0.15f),
    Dots(id = 2, position = 0.3f),
    Dots(id = 3, position = 0.45f),
    Dots(id = 4, position = 0.55f),
    Dots(id = 5, position = 0.6f),
    Dots(id = 6, position = 0.85f),
    Dots(id = 7, position = 1f),
)