package com.example.ui.screens.mimo_teacher

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.sin
import kotlin.random.Random

private data class ConfettiPiece(
    val xFraction: Float,
    val speed: Float,
    val drift: Float,
    val spin: Float,
    val width: Float,
    val height: Float,
    val color: Color
)

/**
 * Lightweight celebratory confetti burst rendered in Compose Canvas.
 * Runs once whenever [triggerKey] changes to a non-null/positive trigger.
 */
@Composable
fun MimoTeacherConfettiOverlay(
    triggerKey: Int,
    modifier: Modifier = Modifier
) {
    if (triggerKey <= 0) return

    val progress = remember(triggerKey) { Animatable(0f) }
    val pieces = remember(triggerKey) {
        val palette = listOf(
            Color(0xFF1877F2),
            Color(0xFF10B981),
            Color(0xFFFBBF24),
            Color(0xFFEC4899),
            Color(0xFF7C3AED),
            Color(0xFFEA580C)
        )
        val rng = Random(triggerKey * 31 + 7)
        List(38) {
            ConfettiPiece(
                xFraction = rng.nextFloat(),
                speed = 0.65f + rng.nextFloat() * 0.85f,
                drift = (rng.nextFloat() - 0.5f) * 90f,
                spin = (rng.nextFloat() - 0.5f) * 540f,
                width = 10f + rng.nextFloat() * 10f,
                height = 6f + rng.nextFloat() * 8f,
                color = palette[rng.nextInt(palette.size)]
            )
        }
    }

    LaunchedEffect(triggerKey) {
        progress.snapTo(0f)
        progress.animateTo(1f, animationSpec = tween(durationMillis = 2200, easing = LinearEasing))
    }

    val t = progress.value
    if (t >= 1f) return

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val alpha = if (t < 0.72f) 1f else ((1f - t) / 0.28f).coerceIn(0f, 1f)
        pieces.forEach { p ->
            val px = p.xFraction * w + sin(t * 7f + p.xFraction * 10f) * p.drift
            val py = (t * p.speed * h * 1.15f) - 40f
            rotate(degrees = t * p.spin, pivot = Offset(px, py)) {
                drawRect(
                    color = p.color.copy(alpha = alpha),
                    topLeft = Offset(px - p.width / 2f, py - p.height / 2f),
                    size = Size(p.width, p.height)
                )
            }
        }
    }
}
