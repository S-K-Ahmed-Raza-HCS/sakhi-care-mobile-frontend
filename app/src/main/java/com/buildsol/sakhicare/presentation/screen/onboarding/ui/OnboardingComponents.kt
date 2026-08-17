package com.buildsol.sakhicare.presentation.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.buildsol.sakhicare.presentation.theme.Background
import com.buildsol.sakhicare.presentation.theme.Border
import com.buildsol.sakhicare.presentation.theme.BlossomPink
import com.buildsol.sakhicare.presentation.theme.DeepRose
import com.buildsol.sakhicare.presentation.theme.RosePink
import com.buildsol.sakhicare.presentation.theme.SurfaceVariant
import com.buildsol.sakhicare.presentation.theme.TextHint
import com.buildsol.sakhicare.presentation.theme.TextPrimary
import com.buildsol.sakhicare.presentation.theme.TextSecondary

@Composable
fun OnboardingTopBar(
    currentPage: Int,
    pageCount: Int,
    onBack: () -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "‹",
            style = MaterialTheme.typography.displayMedium,
            color = TextPrimary,
            modifier = Modifier
                .clickable(onClick = onBack)
                .padding(horizontal = 8.dp),
        )

        Spacer(Modifier.width(12.dp))

        ProgressBar(
            currentPage = currentPage,
            pageCount = pageCount,
            modifier = Modifier.weight(1f),
        )

        Spacer(Modifier.width(12.dp))

        Text(
            text = "Skip",
            style = MaterialTheme.typography.bodyLarge,
            color = TextHint,
            modifier = Modifier.clickable(onClick = onSkip),
        )
    }
}

@Composable
fun ProgressBar(
    currentPage: Int,
    pageCount: Int,
    modifier: Modifier = Modifier,
) {
    val progress = if (pageCount <= 1) 1f
    else ((currentPage + 1).toFloat() / pageCount).coerceIn(0f, 1f)

    Box(
        modifier = modifier
            .height(5.dp)
            .clip(CircleShape)
            .background(SurfaceVariant),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(progress)
                .height(5.dp)
                .clip(CircleShape)
                .background(
                    Brush.horizontalGradient(
                        listOf(RosePink, DeepRose)
                    )
                ),
        )
    }
}

@Composable
fun PrimaryButton(
    text: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val background = if (enabled) {
        Brush.horizontalGradient(listOf(RosePink, DeepRose))
    } else {
        Brush.horizontalGradient(listOf(BlossomPink.copy(alpha = .65f), BlossomPink.copy(alpha = .65f)))
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp)
            .clip(CircleShape)
            .background(background)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
        )
    }
}

@Composable
fun SelectionCard(
    icon: String,
    title: String,
    description: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val background = if (selected) DeepRose else SurfaceVariant
    val titleColor = if (selected) Color.White else TextPrimary
    val bodyColor = if (selected) Color.White.copy(alpha = .9f) else TextSecondary

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(background)
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 17.dp),
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Text(
                text = icon,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.width(32.dp),
            )

            Column(Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = titleColor,
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = bodyColor,
                )
            }
        }
    }
}

@Composable
fun RadioSelectionCard(
    icon: String,
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(SurfaceVariant)
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 19.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = icon,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.width(42.dp),
        )

        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
            modifier = Modifier.weight(1f),
        )

        Box(
            modifier = Modifier
                .size(28.dp)
                .border(2.dp, if (selected) DeepRose else Border, CircleShape)
                .padding(5.dp),
        ) {
            if (selected) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(DeepRose)
                )
            }
        }
    }
}

@Composable
fun DecorativePinkBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .background(
                Brush.linearGradient(
                    listOf(
                        Color(0xFFF8C5D8),
                        Color(0xFFF4B0CB),
                        Color(0xFFEFA0C0),
                    )
                )
            ),
    ) {
        Box(
            modifier = Modifier
                .size(260.dp)
                .align(Alignment.TopStart)
                .offsetCompat(x = (-120).dp, y = (-100).dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(
                            DeepRose.copy(alpha = .40f),
                            RosePink.copy(alpha = .08f),
                            Color.Transparent,
                        )
                    )
                )
        )

        Box(
            modifier = Modifier
                .size(330.dp)
                .align(Alignment.BottomEnd)
                .offsetCompat(x = 120.dp, y = 100.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(
                            BlossomPink.copy(alpha = .75f),
                            RosePink.copy(alpha = .20f),
                            Color.Transparent,
                        )
                    )
                )
        )

        content()
    }
}

// Kept as a tiny helper so the decorative background does not require Canvas.
private fun Modifier.offsetCompat(x: androidx.compose.ui.unit.Dp, y: androidx.compose.ui.unit.Dp): Modifier =
    this.offset(x, y)
