package com.example.ui.components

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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AcademyTeal
import com.example.ui.theme.MimoHighlighterGold
import com.example.ui.theme.MimoStrongInk
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueDark

enum class MimoMascotMood {
    HAPPY,
    WAVING,
    THINKING,
    PROUD
}

/**
 * Original MIMO DZ mascot: a friendly smiling hardcover study-notebook buddy
 * with stitched spine, bright expressive eyes, round glasses, teal bookmark ribbon,
 * and crisp inked outlines matching the tactile notebook identity.
 */
@Composable
fun MimoMascot(
    mood: MimoMascotMood = MimoMascotMood.HAPPY,
    size: Dp = 84.dp,
    modifier: Modifier = Modifier,
    animate: Boolean = true
) {
    val transition = rememberInfiniteTransition(label = "mimo_mascot_idle")
    val bobOffset by if (animate) {
        transition.animateFloat(
            initialValue = -2.5f,
            targetValue = 2.5f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "mimo_bob"
        )
    } else {
        androidx.compose.runtime.remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
    }
    val waveAngle by if (animate && mood == MimoMascotMood.WAVING) {
        transition.animateFloat(
            initialValue = -16f,
            targetValue = 22f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 620, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "mimo_wave"
        )
    } else {
        androidx.compose.runtime.remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
    }

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val stroke = (w * 0.042f).coerceAtLeast(1.8f)
        val bob = (bobOffset / 84f) * h

        // Ground shadow ellipse
        drawOval(
            color = MimoStrongInk.copy(alpha = 0.14f),
            topLeft = Offset(w * 0.20f, h * 0.87f),
            size = Size(w * 0.60f, h * 0.09f)
        )

        // Teal bookmark ribbon sticking out from top
        val ribbonPath = Path().apply {
            moveTo(w * 0.60f, h * 0.18f + bob)
            lineTo(w * 0.60f, h * 0.06f + bob)
            lineTo(w * 0.72f, h * 0.06f + bob)
            lineTo(w * 0.72f, h * 0.18f + bob)
            close()
        }
        drawPath(ribbonPath, color = AcademyTeal)
        drawPath(ribbonPath, color = MimoStrongInk, style = Stroke(width = stroke * 0.8f, join = StrokeJoin.Round))

        // Little cute arms behind body sides
        val leftArmStart = Offset(w * 0.18f, h * 0.56f + bob)
        val rightArmStart = Offset(w * 0.82f, h * 0.56f + bob)

        // Left arm
        val leftArmEnd = when (mood) {
            MimoMascotMood.PROUD -> Offset(w * 0.07f, h * 0.40f + bob)
            MimoMascotMood.THINKING -> Offset(w * 0.28f, h * 0.66f + bob)
            else -> Offset(w * 0.08f, h * 0.62f + bob)
        }
        drawLine(
            color = MimoStrongInk,
            start = leftArmStart,
            end = leftArmEnd,
            strokeWidth = stroke * 1.9f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = RoyalBlue,
            start = leftArmStart,
            end = leftArmEnd,
            strokeWidth = stroke * 1.0f,
            cap = StrokeCap.Round
        )

        // Right arm (waving or holding little pencil)
        if (mood == MimoMascotMood.WAVING) {
            rotate(degrees = waveAngle, pivot = rightArmStart) {
                val end = Offset(w * 0.92f, h * 0.34f + bob)
                drawLine(
                    color = MimoStrongInk,
                    start = rightArmStart,
                    end = end,
                    strokeWidth = stroke * 1.9f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = RoyalBlue,
                    start = rightArmStart,
                    end = end,
                    strokeWidth = stroke * 1.0f,
                    cap = StrokeCap.Round
                )
                drawCircle(color = MimoHighlighterGold, radius = w * 0.048f, center = end)
                drawCircle(color = MimoStrongInk, radius = w * 0.048f, center = end, style = Stroke(stroke * 0.7f))
            }
        } else {
            val end = if (mood == MimoMascotMood.PROUD) {
                Offset(w * 0.93f, h * 0.40f + bob)
            } else {
                Offset(w * 0.92f, h * 0.62f + bob)
            }
            drawLine(
                color = MimoStrongInk,
                start = rightArmStart,
                end = end,
                strokeWidth = stroke * 1.9f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = RoyalBlue,
                start = rightArmStart,
                end = end,
                strokeWidth = stroke * 1.0f,
                cap = StrokeCap.Round
            )
        }

        // Little feet
        val footY = h * 0.84f + bob * 0.35f
        drawLine(
            color = MimoStrongInk,
            start = Offset(w * 0.36f, h * 0.78f + bob),
            end = Offset(w * 0.34f, footY),
            strokeWidth = stroke * 1.9f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = MimoStrongInk,
            start = Offset(w * 0.64f, h * 0.78f + bob),
            end = Offset(w * 0.66f, footY),
            strokeWidth = stroke * 1.9f,
            cap = StrokeCap.Round
        )

        // Back page edge (white stacked sheet effect)
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(w * 0.16f, h * 0.21f + bob),
            size = Size(w * 0.68f, h * 0.62f),
            cornerRadius = CornerRadius(w * 0.16f, w * 0.16f)
        )
        drawRoundRect(
            color = MimoStrongInk,
            topLeft = Offset(w * 0.16f, h * 0.21f + bob),
            size = Size(w * 0.68f, h * 0.62f),
            cornerRadius = CornerRadius(w * 0.16f, w * 0.16f),
            style = Stroke(width = stroke)
        )

        // Main plump hardcover notebook body
        val bodyTopLeft = Offset(w * 0.17f, h * 0.16f + bob)
        val bodySize = Size(w * 0.66f, h * 0.62f)
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF2563EB), RoyalBlue, RoyalBlueDark),
                start = bodyTopLeft,
                end = Offset(bodyTopLeft.x + bodySize.width, bodyTopLeft.y + bodySize.height)
            ),
            topLeft = bodyTopLeft,
            size = bodySize,
            cornerRadius = CornerRadius(w * 0.15f, w * 0.15f)
        )

        // Subtle notebook highlight sheen
        drawRoundRect(
            color = Color.White.copy(alpha = 0.16f),
            topLeft = Offset(w * 0.21f, h * 0.19f + bob),
            size = Size(w * 0.16f, h * 0.54f),
            cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
        )

        // Stitched binding spine along right edge (RTL authentic notebook!)
        drawLine(
            color = Color.White.copy(alpha = 0.65f),
            start = Offset(w * 0.74f, h * 0.21f + bob),
            end = Offset(w * 0.74f, h * 0.73f + bob),
            strokeWidth = stroke * 0.65f,
            cap = StrokeCap.Round,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(w * 0.06f, w * 0.045f), 0f)
        )

        // Outer body ink border
        drawRoundRect(
            color = MimoStrongInk,
            topLeft = bodyTopLeft,
            size = bodySize,
            cornerRadius = CornerRadius(w * 0.15f, w * 0.15f),
            style = Stroke(width = stroke)
        )

        // Cute white notebook label face plate
        val labelTopLeft = Offset(w * 0.24f, h * 0.28f + bob)
        val labelSize = Size(w * 0.45f, h * 0.36f)
        drawRoundRect(
            color = Color(0xFFFFFEFA),
            topLeft = labelTopLeft,
            size = labelSize,
            cornerRadius = CornerRadius(w * 0.09f, w * 0.09f)
        )
        drawRoundRect(
            color = MimoStrongInk,
            topLeft = labelTopLeft,
            size = labelSize,
            cornerRadius = CornerRadius(w * 0.09f, w * 0.09f),
            style = Stroke(width = stroke * 0.75f)
        )

        // Expressive eyes
        val eyeY = h * 0.43f + bob
        val leftEyeX = w * 0.37f
        val rightEyeX = w * 0.56f
        val eyeR = w * 0.046f

        if (mood == MimoMascotMood.PROUD) {
            // Happy curved winking/beaming eyes
            listOf(leftEyeX, rightEyeX).forEach { ex ->
                val arc = Path().apply {
                    moveTo(ex - eyeR, eyeY + eyeR * 0.25f)
                    quadraticTo(ex, eyeY - eyeR * 0.9f, ex + eyeR, eyeY + eyeR * 0.25f)
                }
                drawPath(arc, color = MimoStrongInk, style = Stroke(width = stroke * 0.85f, cap = StrokeCap.Round))
            }
        } else {
            val pupilOffsetX = if (mood == MimoMascotMood.THINKING) w * 0.015f else 0f
            val pupilOffsetY = if (mood == MimoMascotMood.THINKING) -h * 0.012f else 0f
            listOf(leftEyeX, rightEyeX).forEach { ex ->
                // Round smart-glasses rim accent
                drawCircle(
                    color = AcademyTeal.copy(alpha = 0.55f),
                    radius = eyeR * 1.48f,
                    center = Offset(ex, eyeY),
                    style = Stroke(width = stroke * 0.55f)
                )
                drawCircle(
                    color = MimoStrongInk,
                    radius = eyeR,
                    center = Offset(ex + pupilOffsetX, eyeY + pupilOffsetY)
                )
                // Bright eye glint
                drawCircle(
                    color = Color.White,
                    radius = eyeR * 0.35f,
                    center = Offset(ex + pupilOffsetX - eyeR * 0.3f, eyeY + pupilOffsetY - eyeR * 0.3f)
                )
            }
            // Tiny glasses bridge
            drawLine(
                color = AcademyTeal.copy(alpha = 0.65f),
                start = Offset(leftEyeX + eyeR * 1.48f, eyeY),
                end = Offset(rightEyeX - eyeR * 1.48f, eyeY),
                strokeWidth = stroke * 0.55f
            )
        }

        // Cute warm cheeks
        drawCircle(
            color = Color(0xFFFFB4C2).copy(alpha = 0.72f),
            radius = w * 0.036f,
            center = Offset(w * 0.305f, h * 0.505f + bob)
        )
        drawCircle(
            color = Color(0xFFFFB4C2).copy(alpha = 0.72f),
            radius = w * 0.036f,
            center = Offset(w * 0.625f, h * 0.505f + bob)
        )

        // Friendly smile / expression
        val mouthPath = Path().apply {
            when (mood) {
                MimoMascotMood.THINKING -> {
                    moveTo(w * 0.42f, h * 0.545f + bob)
                    quadraticTo(w * 0.465f, h * 0.535f + bob, w * 0.51f, h * 0.55f + bob)
                }
                else -> {
                    moveTo(w * 0.40f, h * 0.53f + bob)
                    quadraticTo(w * 0.465f, h * 0.60f + bob, w * 0.53f, h * 0.53f + bob)
                }
            }
        }
        drawPath(
            path = mouthPath,
            color = MimoStrongInk,
            style = Stroke(width = stroke * 0.8f, cap = StrokeCap.Round)
        )

        // Sparkle star for proud/waving moods
        if (mood == MimoMascotMood.PROUD || mood == MimoMascotMood.WAVING) {
            val sx = w * 0.14f
            val sy = h * 0.14f + bob * 0.5f
            val sr = w * 0.055f
            drawLine(color = MimoHighlighterGold, start = Offset(sx - sr, sy), end = Offset(sx + sr, sy), strokeWidth = stroke * 0.9f, cap = StrokeCap.Round)
            drawLine(color = MimoHighlighterGold, start = Offset(sx, sy - sr), end = Offset(sx, sy + sr), strokeWidth = stroke * 0.9f, cap = StrokeCap.Round)
        }
    }
}
