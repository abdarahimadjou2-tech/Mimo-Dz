package com.example.ui.screens.mimo_teacher

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.teacher.MathMascotMood

/**
 * Playful animated Canvas mascot for "المعلم MIMO".
 * Draws a charming round tutor wearing smart glasses and a graduation cap,
 * reacting to student mood with subtle float, blink, and sparkle animations.
 */
@Composable
fun MimoTeacherMascot(
    mood: MathMascotMood,
    modifier: Modifier = Modifier,
    size: Dp = 76.dp
) {
    val transition = rememberInfiniteTransition(label = "mimo_mascot_anim")
    val bobOffset by transition.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (mood == MathMascotMood.CELEBRATING) 650 else 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bob"
    )
    val tilt by transition.animateFloat(
        initialValue = if (mood == MathMascotMood.CELEBRATING) -6f else -2f,
        targetValue = if (mood == MathMascotMood.CELEBRATING) 6f else 2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (mood == MathMascotMood.CELEBRATING) 700 else 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tilt"
    )
    val pulse by transition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    val haloColor = when (mood) {
        MathMascotMood.HAPPY -> Color(0xFF60A5FA)
        MathMascotMood.THINKING -> Color(0xFFFBBF24)
        MathMascotMood.CELEBRATING -> Color(0xFF34D399)
        MathMascotMood.TEASING -> Color(0xFFF472B6)
    }

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f + bobOffset * (h / 120f)
        val r = minOf(w, h) * 0.34f

        // Soft glowing aura
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(haloColor.copy(alpha = 0.36f), Color.Transparent),
                center = Offset(cx, cy),
                radius = r * 1.48f * pulse
            ),
            radius = r * 1.48f * pulse,
            center = Offset(cx, cy)
        )

        rotate(degrees = tilt, pivot = Offset(cx, cy)) {
            // Graduation cap
            val capPath = Path().apply {
                moveTo(cx, cy - r * 1.38f)
                lineTo(cx + r * 0.95f, cy - r * 0.96f)
                lineTo(cx, cy - r * 0.56f)
                lineTo(cx - r * 0.95f, cy - r * 0.96f)
                close()
            }
            drawPath(capPath, color = Color(0xFF0F172A))
            // Cap top diamond shine
            drawLine(
                color = Color(0xFFFBBF24),
                start = Offset(cx, cy - r * 0.96f),
                end = Offset(cx + r * 0.85f, cy - r * 0.72f),
                strokeWidth = w * 0.032f,
                cap = StrokeCap.Round
            )
            drawCircle(
                color = Color(0xFFFBBF24),
                radius = w * 0.042f,
                center = Offset(cx + r * 0.85f, cy - r * 0.62f)
            )
            // Cap base band
            drawRoundRect(
                color = Color(0xFF1E293B),
                topLeft = Offset(cx - r * 0.5f, cy - r * 0.92f),
                size = Size(r, r * 0.35f),
                cornerRadius = CornerRadius(r * 0.12f, r * 0.12f)
            )

            // Face sphere
            drawCircle(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFFFFFFF), Color(0xFFE0ECFF)),
                    start = Offset(cx - r, cy - r),
                    end = Offset(cx + r, cy + r)
                ),
                radius = r,
                center = Offset(cx, cy + r * 0.06f)
            )
            drawCircle(
                color = Color(0xFF1D4ED8).copy(alpha = 0.25f),
                radius = r,
                center = Offset(cx, cy + r * 0.06f),
                style = Stroke(width = w * 0.028f)
            )

            // Cute rosy cheeks
            drawCircle(
                color = Color(0xFFFDA4AF).copy(alpha = 0.55f),
                radius = r * 0.18f,
                center = Offset(cx - r * 0.56f, cy + r * 0.30f)
            )
            drawCircle(
                color = Color(0xFFFDA4AF).copy(alpha = 0.55f),
                radius = r * 0.18f,
                center = Offset(cx + r * 0.56f, cy + r * 0.30f)
            )

            // Smart glasses frames
            val glassR = r * 0.29f
            val glassY = cy - r * 0.01f
            val leftEyeX = cx - r * 0.36f
            val rightEyeX = cx + r * 0.36f

            drawCircle(
                color = Color(0xFF1E3A8A),
                radius = glassR,
                center = Offset(leftEyeX, glassY),
                style = Stroke(width = w * 0.042f)
            )
            drawCircle(
                color = Color(0xFF1E3A8A),
                radius = glassR,
                center = Offset(rightEyeX, glassY),
                style = Stroke(width = w * 0.042f)
            )
            drawLine(
                color = Color(0xFF1E3A8A),
                start = Offset(leftEyeX + glassR, glassY),
                end = Offset(rightEyeX - glassR, glassY),
                strokeWidth = w * 0.04f,
                cap = StrokeCap.Round
            )

            // Expressive eyes
            when (mood) {
                MathMascotMood.CELEBRATING -> {
                    // Happy crescent eyes ^ ^
                    val lPath = Path().apply {
                        moveTo(leftEyeX - glassR * 0.5f, glassY + glassR * 0.15f)
                        quadraticTo(leftEyeX, glassY - glassR * 0.5f, leftEyeX + glassR * 0.5f, glassY + glassR * 0.15f)
                    }
                    val rPath = Path().apply {
                        moveTo(rightEyeX - glassR * 0.5f, glassY + glassR * 0.15f)
                        quadraticTo(rightEyeX, glassY - glassR * 0.5f, rightEyeX + glassR * 0.5f, glassY + glassR * 0.15f)
                    }
                    drawPath(lPath, color = Color(0xFF0F172A), style = Stroke(width = w * 0.045f, cap = StrokeCap.Round))
                    drawPath(rPath, color = Color(0xFF0F172A), style = Stroke(width = w * 0.045f, cap = StrokeCap.Round))
                }
                MathMascotMood.TEASING -> {
                    // Wink left eye, open right eye
                    drawLine(
                        color = Color(0xFF0F172A),
                        start = Offset(leftEyeX - glassR * 0.42f, glassY),
                        end = Offset(leftEyeX + glassR * 0.42f, glassY),
                        strokeWidth = w * 0.045f,
                        cap = StrokeCap.Round
                    )
                    drawCircle(Color(0xFF0F172A), radius = r * 0.12f, center = Offset(rightEyeX, glassY))
                    drawCircle(Color.White, radius = r * 0.045f, center = Offset(rightEyeX + r * 0.04f, glassY - r * 0.04f))
                }
                MathMascotMood.THINKING -> {
                    drawCircle(Color(0xFF0F172A), radius = r * 0.11f, center = Offset(leftEyeX + r * 0.05f, glassY - r * 0.06f))
                    drawCircle(Color(0xFF0F172A), radius = r * 0.11f, center = Offset(rightEyeX + r * 0.05f, glassY - r * 0.06f))
                }
                MathMascotMood.HAPPY -> {
                    drawCircle(Color(0xFF0F172A), radius = r * 0.12f, center = Offset(leftEyeX, glassY))
                    drawCircle(Color(0xFF0F172A), radius = r * 0.12f, center = Offset(rightEyeX, glassY))
                    drawCircle(Color.White, radius = r * 0.045f, center = Offset(leftEyeX + r * 0.04f, glassY - r * 0.04f))
                    drawCircle(Color.White, radius = r * 0.045f, center = Offset(rightEyeX + r * 0.04f, glassY - r * 0.04f))
                }
            }

            // Expressive mouth
            val mouthY = cy + r * 0.42f
            val mouthPath = Path()
            when (mood) {
                MathMascotMood.CELEBRATING -> {
                    mouthPath.moveTo(cx - r * 0.28f, mouthY - r * 0.04f)
                    mouthPath.quadraticTo(cx, mouthY + r * 0.36f, cx + r * 0.28f, mouthY - r * 0.04f)
                    drawPath(mouthPath, color = Color(0xFF0F172A), style = Stroke(width = w * 0.042f, cap = StrokeCap.Round))
                }
                MathMascotMood.THINKING -> {
                    mouthPath.moveTo(cx - r * 0.18f, mouthY + r * 0.06f)
                    mouthPath.quadraticTo(cx, mouthY - r * 0.04f, cx + r * 0.22f, mouthY + r * 0.08f)
                    drawPath(mouthPath, color = Color(0xFF0F172A), style = Stroke(width = w * 0.038f, cap = StrokeCap.Round))
                }
                MathMascotMood.TEASING -> {
                    mouthPath.moveTo(cx - r * 0.22f, mouthY + r * 0.04f)
                    mouthPath.quadraticTo(cx + r * 0.05f, mouthY + r * 0.26f, cx + r * 0.28f, mouthY - r * 0.06f)
                    drawPath(mouthPath, color = Color(0xFF0F172A), style = Stroke(width = w * 0.04f, cap = StrokeCap.Round))
                }
                MathMascotMood.HAPPY -> {
                    mouthPath.moveTo(cx - r * 0.22f, mouthY)
                    mouthPath.quadraticTo(cx, mouthY + r * 0.22f, cx + r * 0.22f, mouthY)
                    drawPath(mouthPath, color = Color(0xFF0F172A), style = Stroke(width = w * 0.04f, cap = StrokeCap.Round))
                }
            }
        }

        // Celebration sparkles
        if (mood == MathMascotMood.CELEBRATING) {
            drawCircle(Color(0xFFFBBF24), radius = w * 0.04f, center = Offset(w * 0.14f, h * 0.22f))
            drawCircle(Color(0xFF34D399), radius = w * 0.035f, center = Offset(w * 0.87f, h * 0.28f))
            drawCircle(Color(0xFFF472B6), radius = w * 0.03f, center = Offset(w * 0.82f, h * 0.82f))
        }
    }
}
