package com.buildsol.sakhicare.presentation.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import com.buildsol.sakhicare.presentation.screen.dashboard.CycleBarUi

val TypicalCycleRange = 21..35


@Composable
fun CycleBarChart(
    bars: List<CycleBarUi>,
    averageDays: Int?,
    selectedIndex: Int?,
    onBarClick: (Int) -> Unit,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    showValues: Boolean = true,
    typicalRange: IntRange = TypicalCycleRange,
) {
    val scheme = MaterialTheme.colorScheme
    val barColor = scheme.primary
    val bandColor = scheme.secondaryContainer.copy(alpha = 0.6f)
    val gridColor = scheme.outlineVariant
    val avgColor = scheme.tertiary
    val axisStyle = MaterialTheme.typography.labelSmall.copy(color = scheme.onSurfaceVariant)
    val valueStyle = MaterialTheme.typography.labelMedium.copy(color = scheme.onSurface)
    val measurer = rememberTextMeasurer()

    val progress = remember(bars) { Animatable(0f) }
    LaunchedEffect(bars) { progress.animateTo(1f, tween(delayMillis = 300, durationMillis = 700, easing = FastOutSlowInEasing)) }

    val yMax = remember(bars, averageDays, typicalRange) {
        val peak = maxOf(
            bars.maxOfOrNull { it.lengthDays } ?: 0,
            typicalRange.last,
            averageDays ?: 0,
        )
        ((peak + 9) / 10) * 10
    }

    val semanticsModifier =
        if (contentDescription != null) Modifier.semantics { this.contentDescription = contentDescription }
        else Modifier

    Canvas(
        modifier = modifier
            .then(semanticsModifier)
            .pointerInput(bars, yMax) {
                detectTapGestures { tap ->
                    ChartLayout(size.toSize(), this, bars.size, yMax)
                        .barIndexAt(tap.x)
                        ?.let(onBarClick)
                }
            },
    ) {
        val g = ChartLayout(size, this, bars.size, yMax)
        val dash = PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 6.dp.toPx()))

        // 1. Typical range band
        val bandTop = g.yFor(typicalRange.last.toFloat())
        val bandBottom = g.yFor(typicalRange.first.toFloat())
        drawRect(
            color = bandColor,
            topLeft = Offset(g.left, bandTop),
            size = Size(g.right - g.left, bandBottom - bandTop),
        )

        // 2. Dashed grid + Y labels
        for (tick in 0..yMax step 10) {
            val y = g.yFor(tick.toFloat())
            drawLine(
                color = gridColor,
                start = Offset(g.left, y),
                end = Offset(g.right, y),
                strokeWidth = 1.dp.toPx(),
                pathEffect = if (tick == 0) null else dash,
            )
            val label = measurer.measure(tick.toString(), axisStyle)
            drawText(
                label,
                topLeft = Offset(g.left - 8.dp.toPx() - label.size.width, y - label.size.height / 2f),
            )
        }

        // 3. Bars, value labels, month labels
        val barWidth = minOf(g.slotWidth * 0.5f, 56.dp.toPx())
        val corner = CornerRadius(8.dp.toPx())
        bars.forEachIndexed { i, bar ->
            val fullHeight = g.bottom - g.yFor(bar.lengthDays.toFloat())
            val height = fullHeight * progress.value
            val x = g.centerX(i) - barWidth / 2f
            val alpha = if (selectedIndex == null || selectedIndex == i) 1f else 0.45f

            val path = Path().apply {
                addRoundRect(
                    RoundRect(
                        rect = Rect(Offset(x, g.bottom - height), Size(barWidth, height)),
                        topLeft = corner,
                        topRight = corner,
                    ),
                )
            }
            drawPath(path, barColor.copy(alpha = alpha))

            if (showValues) {
                val value = measurer.measure(bar.lengthDays.toString(), valueStyle)
                drawText(
                    value,
                    topLeft = Offset(
                        g.centerX(i) - value.size.width / 2f,
                        g.bottom - height - value.size.height - 4.dp.toPx(),
                    ),
                    alpha = progress.value,
                )
            }

            if (bar.axisLabel.isNotEmpty()) {
                val month = measurer.measure(bar.axisLabel, axisStyle)
                drawText(
                    month,
                    topLeft = Offset(g.centerX(i) - month.size.width / 2f, g.bottom + 6.dp.toPx()),
                )
            }
        }

        // 4. Average line, drawn last so it stays visible over the bars
        averageDays?.let {
            val y = g.yFor(it.toFloat())
            drawLine(
                color = avgColor,
                start = Offset(g.left, y),
                end = Offset(g.right, y),
                strokeWidth = 2.dp.toPx(),
                pathEffect = dash,
            )
        }
    }
}

/** Single source of truth for geometry, used by both drawing and tap hit-testing. */
private class ChartLayout(
    size: Size,
    density: Density,
    private val count: Int,
    private val yMax: Int,
) {
    val left = with(density) { 36.dp.toPx() }
    val top = with(density) { 24.dp.toPx() }
    val right = size.width
    val bottom = size.height - with(density) { 28.dp.toPx() }
    val slotWidth = (right - left) / count

    fun centerX(index: Int) = left + slotWidth * (index + 0.5f)

    fun yFor(value: Float) = bottom - (value / yMax) * (bottom - top)

    fun barIndexAt(x: Float): Int? {
        if (x < left) return null
        val index = ((x - left) / slotWidth).toInt()
        return index.takeIf { it in 0 until count }
    }
}

/** Explains every visual element so nothing in the chart is a mystery. */
@Composable
fun CycleChartLegend(
    averageDays: Int,
    modifier: Modifier = Modifier,
    typicalRange: IntRange = TypicalCycleRange,
) {
    val scheme = MaterialTheme.colorScheme
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        LegendItem("Cycle length") {
            Box(Modifier.size(10.dp).background(scheme.primary, RoundedCornerShape(2.dp)))
        }
        LegendItem("Average ($averageDays days)") {
            val color = scheme.tertiary
            Canvas(Modifier.size(width = 16.dp, height = 10.dp)) {
                drawLine(
                    color = color,
                    start = Offset(0f, size.height / 2),
                    end = Offset(size.width, size.height / 2),
                    strokeWidth = 2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 3.dp.toPx())),
                )
            }
        }
        LegendItem("Typical (${typicalRange.first}–${typicalRange.last} days)") {
            Box(
                Modifier
                    .size(10.dp)
                    .background(scheme.secondaryContainer.copy(alpha = 0.6f), RoundedCornerShape(2.dp)),
            )
        }
    }
}

@Composable
private fun LegendItem(text: String, swatch: @Composable () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        swatch()
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
