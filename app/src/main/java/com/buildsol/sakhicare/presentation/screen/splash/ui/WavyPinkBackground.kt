package com.buildsol.sakhicare.presentation.screen.splash.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope

@Composable
fun WavyBackground(
    modifier: Modifier = Modifier,
    colors:List<Color>
) {


    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Base fill (lightest color)
        drawRect(color = colors[0])

        drawWaveLayer(
            color = colors[1],
            baseY = h * 0.12f,
            amplitude = h * 0.03f,
            width = w,
            height = h
        )
        drawWaveLayer(
            color = colors[2],
            baseY = h * 0.35f,
            amplitude = h * 0.07f,
            width = w,
            height = h
        )
        drawWaveLayer(
            color = colors[3],
            baseY = h * 0.60f,
            amplitude = h * 0.08f,
            width = w,
            height = h
        )
        drawWaveLayer(
            color = colors[4],
            baseY = h * 0.85f,
            amplitude = h * 0.06f,
            width = w,
            height = h
        )
    }
}

private fun DrawScope.drawWaveLayer(
    color: Color,
    baseY: Float,
    amplitude: Float,
    width: Float,
    height: Float,
) {
    val path = Path().apply {
        moveTo(0f, baseY + amplitude * 1.5f)

        cubicTo(
            width * 0.25f, baseY - amplitude,
            width * 0.35f, baseY + amplitude * 1.5f,
            width * 0.55f, baseY
        )
        cubicTo(
            width * 0.75f, baseY - amplitude * 2.2f,
            width * 0.85f, baseY + amplitude,
            width, baseY - amplitude * 1.5f
        )

        // Close down to bottom of canvas, then back to start
        lineTo(width, height)
        lineTo(0f, height)
        close()
    }
    drawPath(path, color = color)
}