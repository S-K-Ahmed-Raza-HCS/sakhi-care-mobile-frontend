package com.buildsol.sakhicare.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.buildsol.sakhicare.presentation.theme.SakhiCareTheme
import com.buildsol.sakhicare.presentation.theme.Shapes


@Composable
fun OnboardingCard(
    modifier: Modifier = Modifier,
    title: String,
    description: String,
    count: Int,
    accentColor: Color,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onNext: () -> Unit,
    countUnit: String? = null,
    canIncrement: Boolean = true,
    canDecrement: Boolean = true,
    onSkip: (() -> Unit)? = null,
    isSelected: Boolean = false,
    icon: @Composable () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background, shape = RoundedCornerShape(16.dp))
            .then(
                if (isSelected) {
                    Modifier.border(2.dp, accentColor, RoundedCornerShape(16.dp))
                } else {
                    Modifier
                }
            )
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Spacer(modifier = Modifier.weight(1f))
            if (onSkip != null) {
                Text(
                    text = "Skip",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.clickable { onSkip() }
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))


        Box(
            modifier = Modifier
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            icon()
        }

        Spacer(modifier = Modifier.height(20.dp))


        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CounterButton(
                icon = Icons.Default.Remove,
                onClick = onDecrement,
                enabled = canDecrement,
                backgroundColor = scheme.surfaceVariant,
                iconTint = scheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.width(20.dp))

            Text(
                text = if (countUnit != null) "$count $countUnit" else count.toString(),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.width(20.dp))

            CounterButton(
                icon = Icons.Default.Add,
                onClick = onIncrement,
                enabled = canIncrement,
                backgroundColor = accentColor,
                iconTint = scheme.onPrimary
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = description,
            style = MaterialTheme.typography.bodySmall,
            color = scheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = onNext,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(24.dp),
            colors = ButtonDefaults.buttonColors(containerColor = accentColor)
        ) {
            Text(text = "Next", color = scheme.onPrimary)
        }
    }
}

@Composable
private fun CounterButton(
    icon: ImageVector,
    onClick: () -> Unit,
    enabled: Boolean,
    backgroundColor: Color,
    iconTint: Color
) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .background(
                color = if (enabled) backgroundColor else backgroundColor.copy(alpha = 0.4f),
                shape = CircleShape
            )
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(18.dp)
        )
    }
}


@Composable
fun PageDots(
    totalPages: Int,
    currentPage: Int,
    activeColor: Color,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        repeat(totalPages) { index ->
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .background(
                        color = if (index <= currentPage) activeColor else scheme.outlineVariant,
                        shape = Shapes.extraSmall
                    )
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun FluidLogCardPreview() {
    var level by remember{ mutableIntStateOf(4) }
    SakhiCareTheme{
        OnboardingCard(
            title = "Fluid Log",
            description = "Log hydration and discharge patterns in seconds.",
            count = level,
            countUnit = "cups",
            accentColor = MaterialTheme.colorScheme.primary,
            onIncrement = {level++},
            onDecrement = {level--},
            onNext = {},
            onSkip = {},
            icon = {
                LevelContainer(
                    modifier = Modifier
                        .size(height = 250.dp, width = 150.dp),
                    level = level,
                    min = 0,
                    max = 10,
                    emptyColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                    shapePath = ::dropletPath
                )
            }
        )
    }
}