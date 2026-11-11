package com.buildsol.sakhicare.presentation.screen.dashboard.ui

import android.util.Size
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import coil3.compose.AsyncImagePainter
import com.buildsol.sakhicare.presentation.component.SakhiButton
import com.buildsol.sakhicare.presentation.component.SakhiImage
import com.buildsol.sakhicare.presentation.theme.SakhiCareTheme
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
@Preview
fun LogDialog(
    avatar: Any? = null,
    name: String = "",
    contentDescription: String? = null,
    circleSize: Dp = 72.dp,
    onContinue: () -> Unit = {},
    onDismissRequest: () -> Unit = {},
) {
    val scheme = MaterialTheme.colorScheme
    val hasAvatar = when (avatar) {
        null -> false
        is String -> avatar.isNotBlank()
        else -> true
    }
    // null = still loading, false = nothing to show (no url, or the load failed), true = image up.
    // Without the "no url" case the flip animation below never settles, since Coil never calls back.
    var imageShown by remember(avatar) { mutableStateOf(if (hasAvatar) null else false) }

    BasicAlertDialog(
        onDismissRequest = onDismissRequest,
        modifier = Modifier.fillMaxWidth(0.88f),
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        LogDialogContent(
            isLoaded = imageShown != null,
            circleSize = circleSize,
            modifier = Modifier.fillMaxWidth(),
            avatar = {
                if (imageShown == true) {
                    SakhiImage(
                        model = avatar,
                        contentDescription = contentDescription,
                        modifier = Modifier.fillMaxSize(),
                        placeholder = null,
                        error = null,
                        onSuccess = { imageShown = true },
                        onError = { imageShown = false },
                    )
                } else {
                    // Fallback for a user who has not set an avatar yet: the initial, like the header.
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = name.firstOrNull()?.uppercase() ?: "?",
                            style = MaterialTheme.typography.titleMedium,
                            color = scheme.onPrimaryContainer,
                        )
                    }
                }
            }
        ) {
            Text(
                text = "Let's set up your cycle so Sakhi can make your experience more relevant to you.",
                style = MaterialTheme.typography.titleMedium,
                color = scheme.onSecondaryContainer,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            Spacer(Modifier.height(28.dp))

            LogInfoRow(
                icon = Icons.Outlined.WbSunny,
                text = "Where you are in your cycle",
                tint = scheme.primary
            )
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 8.dp),
                color = scheme.outlineVariant
            )
            LogInfoRow(
                icon = Icons.Outlined.EventAvailable,
                text = "Your expected next period",
                tint = scheme.tertiary
            )
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 8.dp),
                color = scheme.outlineVariant
            )
            LogInfoRow(
                icon = Icons.Outlined.AutoAwesome,
                text = "Your personal patterns",
                tint = scheme.secondary
            )

            Spacer(Modifier.height(32.dp))

            SakhiButton(
                text = "Continue",
                onClick = onContinue,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun LogInfoRow(
    icon: ImageVector,
    text: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.6f))
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun ImageCircle(
    model:Any?,
    size: Dp,
    modifier:Modifier = Modifier,
    contentDescription:String? = null,
    onSuccess:(AsyncImagePainter.State.Success) -> Unit = {},
){
    Box(modifier = modifier
        .size(size)
        .clip(CircleShape)
    ){

    }
}



@Composable
fun LogDialogContent(
    isLoaded: Boolean,
    modifier: Modifier = Modifier,
    circleSize: Dp = 72.dp,
    avatar: @Composable () -> Unit = {},
    content: @Composable ColumnScope.() -> Unit = {}
) {
    val scheme = MaterialTheme.colorScheme
    val rotation = remember { Animatable(0f) }

    LaunchedEffect(isLoaded) {
        if (!isLoaded) {
            // keep flipping until loaded; the effect is cancelled when isLoaded changes
            rotation.animateTo(
                90f,
                tween(durationMillis = 900, easing = LinearEasing)
            )
        } else {
            val target = (rotation.value / 360f).roundToInt() * 360f
            rotation.animateTo(
                target,
                spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
    }

    Box(
        modifier = modifier.fillMaxWidth(0.8f),
        contentAlignment = Alignment.TopCenter
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = circleSize / 2) // border line now sits at the circle's center
                .border(2.dp, scheme.primary, MaterialTheme.shapes.extraLarge),
            color = scheme.surface,
            shape = MaterialTheme.shapes.extraLarge
        ) {
            Column(
                modifier = Modifier
                    .padding(top = circleSize / 2 + 16.dp, start = 24.dp, end = 24.dp, bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                content = content
            )
        }

        // drawn after the Surface, so it's on top and not clipped
        Box(
            modifier = Modifier
                .size(circleSize)
                .graphicsLayer {
                    rotationX = rotation.value
                    cameraDistance = 12f * density
                }
                .clip(CircleShape)
                .background(scheme.primaryContainer)
                .border(2.dp, scheme.primary, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            avatar()
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun LogDialogContentPreview() {
    SakhiCareTheme {
        Box(modifier = Modifier.fillMaxSize(),
            contentAlignment = androidx.compose.ui.Alignment.Center)
        {
            LogDialog()
        }
    }
}
