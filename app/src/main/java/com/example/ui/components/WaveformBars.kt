package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.sin

@Composable
fun AnimatedWaveformBars(
    isPlaying: Boolean,
    colors: List<Color>,
    modifier: Modifier = Modifier,
    barCount: Int = 6,
    width: Dp = 28.dp,
    height: Dp = 18.dp,
    amplitudeScale: Float = 1f,
    animate: Boolean = true
) {
    val phase = if (isPlaying && animate) {
        val transition = rememberInfiniteTransition(label = "waveform")
        val value by transition.animateFloat(
            initialValue = 0f,
            targetValue = (Math.PI * 2).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "waveform_phase"
        )
        value
    } else {
        0.9f
    }

    Canvas(modifier = modifier.width(width).height(height)) {
        val spacing = size.width / (barCount * 1.85f)
        val barWidth = (size.width - spacing * (barCount - 1)) / barCount
        val brush = Brush.horizontalGradient(
            if (colors.size >= 2) colors else listOf(colors.first(), colors.first())
        )
        for (i in 0 until barCount) {
            val factor = if (isPlaying && animate) {
                val wave = abs(sin(phase + i * 0.85f))
                (0.28f + 0.72f * wave) * amplitudeScale
            } else {
                (0.24f + 0.14f * ((i % 3) + 1)) * 0.7f
            }
            val barHeight = (size.height * factor.coerceIn(0.18f, 1f))
            val left = i * (barWidth + spacing)
            val top = (size.height - barHeight) / 2f
            drawRoundRect(
                brush = brush,
                topLeft = Offset(left, top),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
            )
        }
    }
}

fun formatDuration(seconds: Int): String {
    val clamped = seconds.coerceAtLeast(0)
    val mins = clamped / 60
    val secs = clamped % 60
    return "%d:%02d".format(mins, secs)
}
