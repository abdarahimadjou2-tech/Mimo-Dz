package com.example.ui.screens.mimo_academy

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.teacher.MathMascotMood
import com.example.ui.screens.mimo_teacher.MimoTeacherMascot
import com.example.ui.theme.AcademyNavy
import com.example.ui.theme.AcademyTeal
import com.example.ui.theme.AcademyTealContainer
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DangerRed
import com.example.ui.theme.MimoGridLine
import com.example.ui.theme.MimoHighlighterGold
import com.example.ui.theme.MimoInkBorder
import com.example.ui.theme.MimoMarginAccent
import com.example.ui.theme.MimoShadowInk
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueContainer
import com.example.ui.theme.StickyNoteTape
import com.example.ui.theme.StickyNoteYellow
import com.example.ui.theme.SurfaceBackground
import com.example.ui.theme.TajawalFontFamily
import com.example.ui.theme.VerifiedGold
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Distinct MIMO DZ tactile graph-paper canvas with cool subtle grid lines
 * and a delicate teal academic margin line (100% MIMO DZ identity).
 */
@Composable
fun MimoTactileBackground(
    modifier: Modifier = Modifier,
    baseColor: Color = SurfaceBackground,
    gridColor: Color = MimoGridLine,
    showMarginAccent: Boolean = true,
    gridStepDp: Dp = 24.dp,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(baseColor)
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val step = gridStepDp.toPx()
            if (step > 4f) {
                var x = step
                while (x < size.width) {
                    drawLine(
                        color = gridColor,
                        start = Offset(x, 0f),
                        end = Offset(x, size.height),
                        strokeWidth = 1.dp.toPx()
                    )
                    x += step
                }
                var y = step
                while (y < size.height) {
                    drawLine(
                        color = gridColor,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1.dp.toPx()
                    )
                    y += step
                }
            }
            if (showMarginAccent) {
                val marginX = size.width - 22.dp.toPx()
                drawLine(
                    color = MimoMarginAccent.copy(alpha = 0.72f),
                    start = Offset(marginX, 0f),
                    end = Offset(marginX, size.height),
                    strokeWidth = 1.6.dp.toPx()
                )
            }
        }
        content()
    }
}

/**
 * Crisp tactile sticker card with a bold MIMO Navy border and solid bottom-offset shadow.
 * Supports subtle tilt and an optional top pin dot for pinned-board layouts.
 */
@Composable
fun MimoTactileCard(
    modifier: Modifier = Modifier,
    containerColor: Color = CardWhite,
    borderColor: Color = MimoInkBorder,
    shadowColor: Color = MimoShadowInk.copy(alpha = 0.14f),
    borderWidth: Dp = 1.6.dp,
    cornerRadius: Dp = 18.dp,
    shadowOffset: Dp = 3.5.dp,
    tiltDegrees: Float = 0f,
    showPinColor: Color? = null,
    onClick: (() -> Unit)? = null,
    testTag: String? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .rotate(tiltDegrees)
            .padding(bottom = shadowOffset)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
    ) {
        // Solid offset shadow layer
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = shadowOffset)
                .clip(shape)
                .background(shadowColor)
        )
        // Main card surface
        Surface(
            modifier = Modifier
                .fillMaxWidth(),
            shape = shape,
            color = containerColor,
            border = BorderStroke(borderWidth, borderColor)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (onClick != null) {
                            Modifier.clickable(onClick = onClick)
                        } else Modifier
                    ),
                content = content
            )
        }
        if (showPinColor != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = (-6).dp)
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(showPinColor)
                    .border(1.5.dp, MimoInkBorder, CircleShape)
            )
        }
    }
}

/**
 * Chunky tactile 3D button with crisp outline and solid bottom ledge.
 */
@Composable
fun MimoTactileButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = RoyalBlue,
    contentColor: Color = Color.White,
    ledgeColor: Color = AcademyNavy,
    borderColor: Color = MimoInkBorder,
    enabled: Boolean = true,
    fontSize: TextUnit = 14.5.sp,
    cornerRadius: Dp = 16.dp,
    testTag: String? = null
) {
    val shape = RoundedCornerShape(cornerRadius)
    val effectiveBg = if (enabled) containerColor else Color(0xFFDDE3EE)
    val effectiveLedge = if (enabled) ledgeColor else Color(0xFF94A3B8)
    val effectiveFg = if (enabled) contentColor else Color(0xFF64748B)
    val ledgeDp = if (enabled) 4.dp else 2.dp

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .padding(bottom = ledgeDp)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = ledgeDp)
                .clip(shape)
                .background(effectiveLedge)
        )
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = shape,
            color = effectiveBg,
            border = BorderStroke(1.5.dp, if (enabled) borderColor else Color(0xFF94A3B8))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = enabled, onClick = onClick)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = text,
                    color = effectiveFg,
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = fontSize,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Tilted highlighter banner pill for section & setup titles.
 */
@Composable
fun MimoHighlightedTitle(
    text: String,
    modifier: Modifier = Modifier,
    highlightColor: Color = MimoHighlighterGold,
    textColor: Color = AcademyNavy,
    fontSize: TextUnit = 22.sp,
    tiltDegrees: Float = -1.6f
) {
    Box(
        modifier = modifier
            .rotate(tiltDegrees)
            .clip(RoundedCornerShape(10.dp))
            .background(highlightColor)
            .border(1.4.dp, MimoInkBorder.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
            .padding(horizontal = 14.dp, vertical = 5.dp)
    ) {
        Text(
            text = text,
            color = textColor,
            fontFamily = CairoFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = fontSize,
            textAlign = TextAlign.Center
        )
    }
}

/**
 * Clean tactile sticky note card with translucent top tape strip.
 */
@Composable
fun MimoStickyNoteCard(
    text: String,
    modifier: Modifier = Modifier,
    title: String? = null,
    noteColor: Color = StickyNoteYellow,
    tapeColor: Color = StickyNoteTape,
    tiltDegrees: Float = -0.8f
) {
    Box(
        modifier = modifier
            .rotate(tiltDegrees)
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 3.dp)
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = 3.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(MimoShadowInk.copy(alpha = 0.12f))
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(noteColor)
                .border(1.2.dp, MimoInkBorder.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            if (!title.isNullOrBlank()) {
                Text(
                    text = title,
                    color = AcademyNavy,
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
            Text(
                text = text,
                color = AcademyNavy.copy(alpha = 0.9f),
                fontFamily = TajawalFontFamily,
                fontSize = 12.5.sp,
                lineHeight = 19.sp
            )
        }
        // Top tape accent
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-7).dp)
                .width(56.dp)
                .height(14.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(tapeColor)
        )
    }
}

/**
 * Crisp bordered speech bubble used next to MimoTeacherMascot.
 */
@Composable
fun MimoSpeechBubble(
    text: String,
    modifier: Modifier = Modifier,
    subText: String? = null,
    containerColor: Color = CardWhite,
    borderColor: Color = MimoInkBorder,
    accentColor: Color = RoyalBlue
) {
    MimoTactileCard(
        modifier = modifier,
        containerColor = containerColor,
        borderColor = borderColor,
        borderWidth = 1.4.dp,
        cornerRadius = 16.dp,
        shadowOffset = 2.5.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = text,
                color = AcademyNavy,
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.5.sp,
                lineHeight = 18.sp
            )
            if (!subText.isNullOrBlank()) {
                Text(
                    text = subText,
                    color = accentColor,
                    fontFamily = TajawalFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.5.sp,
                    lineHeight = 16.sp
                )
            }
        }
    }
}

/**
 * Rectangular stepped progress indicator for onboarding wizard & lesson step sessions.
 */
@Composable
fun MimoTactileProgressSegments(
    totalSteps: Int,
    currentStep: Int, // 0-indexed active step
    modifier: Modifier = Modifier,
    activeColor: Color = RoyalBlue,
    completedColor: Color = AcademyTeal,
    inactiveColor: Color = Color(0xFFDCE4EF)
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 0 until totalSteps.coerceAtLeast(1)) {
            val fill = when {
                i < currentStep -> completedColor
                i == currentStep -> activeColor
                else -> inactiveColor
            }
            Box(
                modifier = Modifier
                    .weight(if (i == currentStep) 1.6f else 1f)
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(fill)
                    .border(
                        width = if (i == currentStep) 1.dp else 0.dp,
                        color = if (i == currentStep) MimoInkBorder.copy(alpha = 0.45f) else Color.Transparent,
                        shape = RoundedCornerShape(4.dp)
                    )
            )
        }
    }
}

/**
 * Pure MIMO DZ circular achievement seal/stamp displayed on station completion.
 */
@Composable
fun MimoWilayaAchievementBadge(
    wilayaName: String,
    stationLabel: String,
    accentColor: Color = AcademyTeal,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .rotate(-6f)
            .size(126.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = size.minDimension / 2f
            drawCircle(
                color = accentColor.copy(alpha = 0.10f),
                radius = radius - 2.dp.toPx()
            )
            drawCircle(
                color = accentColor,
                radius = radius - 4.dp.toPx(),
                style = Stroke(width = 3.dp.toPx())
            )
            drawCircle(
                color = accentColor,
                radius = radius - 10.dp.toPx(),
                style = Stroke(
                    width = 1.6.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                )
            )
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(1.dp),
            modifier = Modifier.padding(12.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Verified,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = "MIMO DZ",
                color = accentColor,
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 11.sp
            )
            Text(
                text = wilayaName,
                color = AcademyNavy,
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Text(
                text = stationLabel,
                color = MutedSlate,
                fontFamily = TajawalFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 9.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Tactile Exit Session Confirmation Dialog with MimoTeacherMascot.
 */
@Composable
fun MimoExitSessionDialog(
    title: String = "تخرج من الجلسة؟",
    message: String = "إذا خرجت الآن، التقدم غير المحفوظ في هذه الخطوة ما يتحسبش.",
    continueLabel: String = "نكمّل القراية",
    exitLabel: String = "نخرج",
    onContinue: () -> Unit,
    onExit: () -> Unit
) {
    Dialog(onDismissRequest = onContinue) {
        MimoTactileCard(
            containerColor = CardWhite,
            borderColor = MimoInkBorder,
            cornerRadius = 26.dp,
            shadowOffset = 5.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MimoTeacherMascot(mood = MathMascotMood.THINKING, size = 84.dp)
                Text(
                    text = title,
                    color = AcademyNavy,
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 20.sp,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = message,
                    color = MutedSlate,
                    fontFamily = TajawalFontFamily,
                    fontSize = 13.5.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 20.sp
                )
                MimoTactileButton(
                    text = continueLabel,
                    onClick = onContinue,
                    containerColor = RoyalBlue,
                    ledgeColor = AcademyNavy,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "exit_dialog_continue_btn"
                )
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onExit)
                        .padding(horizontal = 24.dp, vertical = 10.dp)
                        .testTag("exit_dialog_confirm_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = exitLabel,
                        color = DangerRed,
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.5.sp
                    )
                }
            }
        }
    }
}

/**
 * Interactive Circular Daily Study-Time Dial (shared by Setup Wizard & Tools Screen).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MimoStudyTimeDial(
    minutes: Int,
    daysUntilBac: Int,
    onMinutesChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = RoyalBlue
) {
    val clamped = minutes.coerceIn(15, 180)
    val sweepTarget = (clamped / 120f).coerceIn(0.08f, 1f) * 360f
    val animatedSweep by animateFloatAsState(
        targetValue = sweepTarget,
        animationSpec = tween(durationMillis = 360),
        label = "study_dial_sweep"
    )
    val totalHours = ((clamped * daysUntilBac) / 60.0).toInt().coerceAtLeast(1)
    val stationsPerDay = (clamped / 20).coerceAtLeast(1)
    val quizzesPerDay = (clamped / 4).coerceAtLeast(5)
    val presets = listOf(15, 30, 45, 60, 90, 120)

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Circular Canvas Dial
        Box(
            modifier = Modifier.size(196.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = 14.dp.toPx()
                val pad = stroke / 2f + 10.dp.toPx()
                val dialSize = size.minDimension - pad * 2f
                val topLeft = Offset((size.width - dialSize) / 2f, (size.height - dialSize) / 2f)
                val center = Offset(size.width / 2f, size.height / 2f)
                val radius = dialSize / 2f

                // Outer decorative border circle
                drawCircle(
                    color = MimoInkBorder,
                    radius = radius + stroke / 2f + 3.dp.toPx(),
                    center = center,
                    style = Stroke(width = 2.dp.toPx())
                )
                // Inner cream-white face
                drawCircle(
                    color = CardWhite,
                    radius = radius - stroke / 2f,
                    center = center
                )
                // Soft filled sector showing chosen time slice
                drawArc(
                    color = accentColor.copy(alpha = 0.14f),
                    startAngle = -90f,
                    sweepAngle = animatedSweep,
                    useCenter = true,
                    topLeft = topLeft,
                    size = Size(dialSize, dialSize)
                )
                // Track arc
                drawArc(
                    color = Color(0xFFE2E8F0),
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = Size(dialSize, dialSize),
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
                // Active progress arc
                drawArc(
                    brush = Brush.sweepGradient(listOf(accentColor, AcademyTeal, accentColor)),
                    startAngle = -90f,
                    sweepAngle = animatedSweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = Size(dialSize, dialSize),
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
                // Clock tick marks
                for (i in 0 until 12) {
                    val ang = (i * 30.0 - 90.0) * PI / 180.0
                    val innerR = radius - stroke - 8.dp.toPx()
                    val outerR = radius - stroke - 2.dp.toPx()
                    drawLine(
                        color = if (i % 3 == 0) MimoInkBorder else MutedSlate.copy(alpha = 0.5f),
                        start = Offset(center.x + (innerR * cos(ang)).toFloat(), center.y + (innerR * sin(ang)).toFloat()),
                        end = Offset(center.x + (outerR * cos(ang)).toFloat(), center.y + (outerR * sin(ang)).toFloat()),
                        strokeWidth = if (i % 3 == 0) 2.2.dp.toPx() else 1.2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
                // Knob on arc end
                val knobAng = (-90.0 + animatedSweep) * PI / 180.0
                val knobCenter = Offset(
                    center.x + (radius * cos(knobAng)).toFloat(),
                    center.y + (radius * sin(knobAng)).toFloat()
                )
                drawCircle(color = MimoInkBorder, radius = 10.dp.toPx(), center = knobCenter)
                drawCircle(color = MimoHighlighterGold, radius = 7.dp.toPx(), center = knobCenter)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "$clamped",
                    color = AcademyNavy,
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 38.sp,
                    lineHeight = 40.sp
                )
                Text(
                    text = "دقيقة / يوم",
                    color = MutedSlate,
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }

        // -5 / +5 Steppers (48dp touch targets!)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(enabled = clamped > 15) { onMinutesChange((clamped - 5).coerceAtLeast(15)) }
                    .testTag("study_dial_minus"),
                shape = CircleShape,
                color = CardWhite,
                border = BorderStroke(1.5.dp, MimoInkBorder)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Remove, contentDescription = "نقص 5 دقائق", tint = AcademyNavy)
                }
            }
            MimoHighlightedTitle(
                text = "≈ $totalHours ساعة حتى الباك",
                highlightColor = AcademyTealContainer,
                textColor = AcademyNavy,
                fontSize = 13.5.sp,
                tiltDegrees = 0f
            )
            Surface(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(enabled = clamped < 180) { onMinutesChange((clamped + 5).coerceAtMost(180)) }
                    .testTag("study_dial_plus"),
                shape = CircleShape,
                color = CardWhite,
                border = BorderStroke(1.5.dp, MimoInkBorder)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Add, contentDescription = "زيد 5 دقائق", tint = AcademyNavy)
                }
            }
        }

        // Quick preset chips
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            presets.forEach { preset ->
                val selected = clamped == preset
                Surface(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onMinutesChange(preset) }
                        .testTag("study_preset_$preset"),
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) accentColor else CardWhite,
                    border = BorderStroke(1.4.dp, if (selected) MimoInkBorder else Color(0xFFCBD5E1))
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${preset} د",
                            color = if (selected) Color.White else AcademyNavy,
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp
                        )
                    }
                }
            }
        }

        // Live breakdown cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatSummaryPill("$stationsPerDay محطة", "يومياً", accentColor, RoyalBlueContainer, Modifier.weight(1f))
            StatSummaryPill("$quizzesPerDay سؤال", "تدريب يومي", AcademyTeal, AcademyTealContainer, Modifier.weight(1f))
            StatSummaryPill("$daysUntilBac يوم", "باقي للباك", VerifiedGold, Color(0xFFFEF3C7), Modifier.weight(1f))
        }
    }
}
