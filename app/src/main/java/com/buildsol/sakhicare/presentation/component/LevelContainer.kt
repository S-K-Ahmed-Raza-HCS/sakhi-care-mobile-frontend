package com.buildsol.sakhicare.presentation.component

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin


@Composable
fun LevelContainer(
    modifier: Modifier = Modifier,
    level: Int,
    min: Int = 0,
    max: Int = 10,
    fill: Boolean = true,
    emptyColor: Color = Color.Unspecified,
    fillColorLight: Color = Color.Unspecified,
    fillColorDark: Color = Color.Unspecified,
    outlineColor: Color = Color.Unspecified,
    strokeWidthPx: Float = 6f,
    waveEnabled: Boolean = true,
    waveHeightPx: Float = 6f,
    background: Color = Color.Transparent,
    shapePath: (width: Float, height: Float) -> Path
) {
    val scheme = MaterialTheme.colorScheme

    // Resolve default colors from theme when unspecified
    val resolvedEmptyColor = if (emptyColor == Color.Unspecified) scheme.surfaceVariant else emptyColor
    val resolvedFillColorLight = if (fillColorLight == Color.Unspecified) scheme.primaryContainer else fillColorLight
    val resolvedFillColorDark = if (fillColorDark == Color.Unspecified) scheme.primary else fillColorDark
    val resolvedOutlineColor = if (outlineColor == Color.Unspecified) scheme.outlineVariant else outlineColor

    val fillFraction by remember(level, min, max) {
        derivedStateOf {
            val clamped = level.coerceIn(min, max)
            if (max == min) 0f else (clamped - min).toFloat() / (max - min).toFloat()
        }
    }

    val animatedFill by animateFloatAsState(
        targetValue = fillFraction,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        )
    )

    val infiniteTransition = rememberInfiniteTransition(label = "wave")
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = LinearEasing)
        ),
        label = "wavePhase"
    )

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(background)
    ) {
        val width = size.width
        val height = size.height
        val outline = shapePath(width, height)

        clipPath(outline) {
            val surfaceY = height * (1f - animatedFill)

            drawRect(color = resolvedEmptyColor, size = size)

            if (fill) {
                val wave = Path().apply {
                    moveTo(0f, surfaceY)
                    val waveLength = width / 1.5f
                    var x = 0f
                    while (x <= width) {
                        val y = if (waveEnabled) {
                            surfaceY + sin((x / waveLength) * 2 * PI + wavePhase).toFloat() * waveHeightPx
                        } else {
                            surfaceY
                        }
                        lineTo(x, y)
                        x += 4f
                    }
                    lineTo(width, height)
                    lineTo(0f, height)
                    close()
                }

                drawPath(
                    path = wave,
                    brush = Brush.verticalGradient(
                        colors = listOf(resolvedFillColorLight, resolvedFillColorDark),
                        startY = surfaceY,
                        endY = height
                    )
                )

                drawPath(
                    path = wave,
                    brush = Brush.verticalGradient(
                        colors = listOf(resolvedFillColorLight.copy(alpha = 0.55f), Color.Transparent),
                        startY = surfaceY,
                        endY = surfaceY + waveHeightPx * 4
                    )
                )
            }
        }

        drawPath(
            path = outline,
            color = resolvedOutlineColor,
            style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

fun glassPath(width: Float, height: Float): Path {
    val glassWidth = width
    val glassHeight = height
    val left = (width - glassWidth) / 2f
    val right = left + glassWidth
    val top = (height - glassHeight) / 2f
    val bottom = top + glassHeight
    val curve = glassWidth * 0.12f

    return Path().apply {
        moveTo(left, top)
        lineTo(right, top)
        quadraticTo(right, bottom - curve, right - curve, bottom)
        lineTo(left + curve, bottom)
        cubicTo(left + curve, bottom, left, bottom - curve, left, top)
        close()
    }
}

fun dropletPath(width: Float, height: Float): Path {
    val cx = width / 2f
    val r = width * 0.48f
    val topY = height * 0f
    val bottomY = height * 01f

    return Path().apply {
        moveTo(cx, topY)
        cubicTo(
            cx + r * 1.3f, topY + (bottomY - topY) * 0.55f,
            cx + r, bottomY,
            cx, bottomY
        )
        cubicTo(
            cx - r, bottomY,
            cx - r * 1.3f, topY + (bottomY - topY) * 0.55f,
            cx, topY
        )
        close()
    }
}

@Composable
fun WaterLog(
    modifier: Modifier = Modifier,
    fill: Boolean = true,
    level: Int = 0,
    max: Int = 9,
    min: Int = 3
) {
    val scheme = MaterialTheme.colorScheme
    LevelContainer(
        modifier = modifier,
        level = level,
        min = min,
        max = max,
        fill = fill,
        fillColorLight = scheme.primaryContainer,
        fillColorDark = scheme.primary,
        emptyColor = scheme.surfaceVariant,
        outlineColor = scheme.outlineVariant,
        shapePath = ::glassPath
    )
}

@Composable
fun PadLog(
    modifier: Modifier = Modifier,
    fill: Boolean = true,
    level: Int = 0,
    max: Int = 5,
    min: Int = 0
) {
    val scheme = MaterialTheme.colorScheme
    LevelContainer(
        modifier = modifier,
        level = level,
        min = min,
        max = max,
        fill = fill,
        fillColorLight = scheme.secondaryContainer,
        fillColorDark = scheme.secondary,
        // less wave motion on a droplet — it reads oddly on a small shape
        waveHeightPx = 3f,
        shapePath = ::dropletPath,
        emptyColor = scheme.surfaceVariant,
        outlineColor = scheme.outlineVariant
    )
}

@Preview(showBackground = true)
@Composable
private fun WaterLogPreview() {
    MaterialTheme {
        WaterLog(
            modifier = Modifier.background(MaterialTheme.colorScheme.primary).fillMaxSize(),
            level = 6
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PadLogPreview() {
    MaterialTheme {
        PadLog(
            modifier = Modifier.background(MaterialTheme.colorScheme.primary).fillMaxSize(),
            level = 6,
            min = 1,
            max = 10
        )
    }
}