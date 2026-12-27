package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AcademyNavy
import com.example.ui.theme.AcademyTeal
import com.example.ui.theme.CardWhite
import com.example.ui.theme.IbmPlexSansArabicFontFamily
import com.example.ui.theme.IndigoAccent
import com.example.ui.theme.MimoHighlighterGold
import com.example.ui.theme.MimoInkBorder
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.ObsidianNavy
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ReadexProFontFamily
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueBright
import com.example.ui.theme.RoyalBlueDark
import com.example.ui.theme.StickyNoteTape
import com.example.ui.theme.StickyNoteYellow
import com.example.ui.theme.StudioBg
import kotlin.math.PI
import kotlin.math.sin

/**
 * Clean, airy flagship studio canvas with subtle ambient radial cobalt & emerald light washes.
 * Replaces the previous graph-paper grid & margin rule with a polished modern aesthetic.
 */
@Composable
fun MimoNotebookBackground(
    modifier: Modifier = Modifier,
    baseColor: Color = StudioBg,
    gridColor: Color = Color.Transparent,
    showMarginAccent: Boolean = false,
    gridStepDp: Dp = 24.dp,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(baseColor)
            .drawWithCache {
                val cobaltCenter = Offset(size.width * 0.85f, size.height * 0.04f)
                val cobaltRadius = (size.width * 0.78f).coerceAtLeast(1f)
                val cobaltBrush = Brush.radialGradient(
                    colors = listOf(RoyalBlue.copy(alpha = 0.08f), Color.Transparent),
                    center = cobaltCenter,
                    radius = cobaltRadius
                )
                val tealCenter = Offset(size.width * 0.12f, size.height * 0.18f)
                val tealRadius = (size.width * 0.62f).coerceAtLeast(1f)
                val tealBrush = Brush.radialGradient(
                    colors = listOf(AcademyTeal.copy(alpha = 0.06f), Color.Transparent),
                    center = tealCenter,
                    radius = tealRadius
                )
                onDrawBehind {
                    drawCircle(brush = cobaltBrush, center = cobaltCenter, radius = cobaltRadius)
                    drawCircle(brush = tealBrush, center = tealCenter, radius = tealRadius)
                }
            },
        content = content
    )
}

/**
 * Sleek flagship elevated card with generous rounded corners and refined soft elevation.
 */
@Composable
fun MimoNotebookCard(
    modifier: Modifier = Modifier,
    containerColor: Color = CardWhite,
    borderColor: Color = Color(0xFFE7EEF6),
    shadowColor: Color = ObsidianNavy.copy(alpha = 0.08f),
    borderWidth: Dp = 1.dp,
    cornerRadius: Dp = 22.dp,
    shadowOffset: Dp = 0.dp,
    tiltDegrees: Float = 0f,
    showPinColor: Color? = null,
    onClick: (() -> Unit)? = null,
    testTag: String? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(if (tiltDegrees != 0f) Modifier.rotate(tiltDegrees) else Modifier)
            .shadow(
                elevation = 2.dp,
                shape = shape,
                ambientColor = shadowColor,
                spotColor = shadowColor
            )
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
        shape = shape,
        color = containerColor,
        border = if (borderWidth > 0.dp && borderColor != Color.Transparent) {
            BorderStroke(borderWidth, borderColor)
        } else null
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
            content = content
        )
    }
}

/**
 * Modern high-craft primary CTA button with smooth gradient fill and crisp depth.
 */
@Composable
fun MimoNotebookButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = RoyalBlue,
    contentColor: Color = Color.White,
    ledgeColor: Color = RoyalBlueDark,
    borderColor: Color = Color.Transparent,
    enabled: Boolean = true,
    fontSize: TextUnit = 15.sp,
    cornerRadius: Dp = 16.dp,
    leadingContent: (@Composable () -> Unit)? = null,
    testTag: String? = null
) {
    val shape = RoundedCornerShape(cornerRadius)
    val effectiveFg = if (enabled) contentColor else Color(0xFF94A3B8)
    val isDarkOrBrand = containerColor != CardWhite && containerColor != Color.White && containerColor != Color.Transparent

    val bgBrush = when {
        !enabled -> Brush.horizontalGradient(listOf(Color(0xFFE2E8F0), Color(0xFFE2E8F0)))
        isDarkOrBrand -> Brush.horizontalGradient(listOf(containerColor, ledgeColor))
        else -> Brush.horizontalGradient(listOf(containerColor, containerColor))
    }

    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .then(
                if (enabled && isDarkOrBrand) {
                    Modifier.shadow(
                        elevation = 6.dp,
                        shape = shape,
                        ambientColor = containerColor.copy(alpha = 0.35f),
                        spotColor = containerColor.copy(alpha = 0.35f)
                    )
                } else Modifier
            )
            .clip(shape)
            .background(bgBrush)
            .clickable(enabled = enabled, onClick = onClick)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
        shape = shape,
        color = Color.Transparent,
        border = if (enabled && borderColor != Color.Transparent) BorderStroke(1.dp, borderColor) else null
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (leadingContent != null) {
                leadingContent()
                Spacer(modifier = Modifier.width(10.dp))
            }
            Text(
                text = text,
                color = effectiveFg,
                fontFamily = ReadexProFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = fontSize,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Clean flagship highlight pill badge.
 */
@Composable
fun MimoHighlightedTitle(
    text: String,
    modifier: Modifier = Modifier,
    highlightColor: Color = MimoHighlighterGold,
    textColor: Color = AcademyNavy,
    fontSize: TextUnit = 20.sp,
    tiltDegrees: Float = 0f
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(highlightColor)
            .padding(horizontal = 16.dp, vertical = 7.dp)
    ) {
        Text(
            text = text,
            color = textColor,
            fontFamily = ReadexProFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = fontSize,
            textAlign = TextAlign.Center
        )
    }
}

/**
 * Clean modern callout / announcement banner card.
 */
@Composable
fun MimoStickyNote(
    text: String,
    modifier: Modifier = Modifier,
    title: String? = null,
    noteColor: Color = StickyNoteYellow,
    tapeColor: Color = StickyNoteTape,
    tiltDegrees: Float = 0f
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = noteColor,
        border = BorderStroke(1.dp, tapeColor.copy(alpha = 0.45f)),
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 44.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(34.dp)
                    .clip(CircleShape)
                    .background(tapeColor.copy(alpha = 0.9f))
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                if (!title.isNullOrBlank()) {
                    Text(
                        text = title,
                        color = AcademyNavy,
                        fontFamily = ReadexProFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
                Text(
                    text = text,
                    color = AcademyNavy.copy(alpha = 0.86f),
                    fontFamily = IbmPlexSansArabicFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                    textAlign = TextAlign.Start
                )
            }
        }
    }
}

/**
 * Crisp underlined display text with clean brand accent rule.
 */
@Composable
fun MimoUnderlinedText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = AcademyNavy,
    underlineColor: Color = RoyalBlue,
    fontSize: TextUnit = 15.sp,
    fontFamily: androidx.compose.ui.text.font.FontFamily = ReadexProFontFamily,
    wavy: Boolean = false
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = text,
            color = color,
            fontFamily = fontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = fontSize,
            textAlign = TextAlign.Center
        )
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (wavy) 6.dp else 4.dp)
                .padding(horizontal = 4.dp)
        ) {
            if (wavy) {
                val p = Path().apply {
                    moveTo(0f, size.height * 0.55f)
                    val waves = 8
                    val step = size.width / waves
                    for (i in 0 until waves) {
                        val sx = i * step
                        val cy = if (i % 2 == 0) 0f else size.height
                        quadraticTo(sx + step / 2f, cy, sx + step, size.height * 0.55f)
                    }
                }
                drawPath(
                    path = p,
                    color = underlineColor,
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            } else {
                drawLine(
                    color = underlineColor,
                    start = Offset(0f, size.height / 2f),
                    end = Offset(size.width, size.height / 2f),
                    strokeWidth = 2.5.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

/**
 * Flagship dark obsidian brand hero emblem for login/splash screens.
 */
@Composable
fun MimoNotebookCoverHero(
    modifier: Modifier = Modifier,
    subtitle: String = "دورات • مجتمع • تحديات"
) {
    Box(
        modifier = modifier
            .width(210.dp)
            .height(220.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        // Layered dark obsidian badge card with glowing rings
        Surface(
            modifier = Modifier
                .width(184.dp)
                .height(172.dp)
                .shadow(
                    elevation = 20.dp,
                    shape = RoundedCornerShape(32.dp),
                    ambientColor = RoyalBlue.copy(alpha = 0.38f),
                    spotColor = RoyalBlue.copy(alpha = 0.42f)
                ),
            shape = RoundedCornerShape(32.dp),
            color = Color.Transparent
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(ObsidianNavy, ObsidianSurface, RoyalBlueDark)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        color = RoyalBlueBright.copy(alpha = 0.22f),
                        radius = size.minDimension * 0.52f,
                        center = Offset(size.width * 0.85f, size.height * 0.15f)
                    )
                    drawCircle(
                        color = AcademyTeal.copy(alpha = 0.20f),
                        radius = size.minDimension * 0.38f,
                        center = Offset(size.width * 0.15f, size.height * 0.88f)
                    )
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(16.dp)
                ) {
                    Spacer(modifier = Modifier.height(18.dp))
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "MIMO",
                                fontFamily = ReadexProFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 26.sp,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = RoyalBlueBright
                            ) {
                                Text(
                                    text = "DZ",
                                    fontFamily = ReadexProFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 18.sp,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Box(
                        modifier = Modifier
                            .width(58.dp)
                            .height(3.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.horizontalGradient(listOf(MimoHighlighterGold, AcademyTeal))
                            )
                    )
                    Text(
                        text = subtitle,
                        fontFamily = IbmPlexSansArabicFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.84f),
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                }
            }
        }

        // Animated floating mascot crest
        MimoMascot(
            mood = MimoMascotMood.WAVING,
            size = 76.dp,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = 0.dp)
        )
    }
}

/**
 * Sleek animated loading screen matching the flagship obsidian studio aesthetic.
 */
@Composable
fun MimoNotebookLoadingScreen(
    headline: String = "نحضّرو مساحتك...",
    subtitle: String = "منصة MIMO DZ الطلابية",
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "studio_pulse")
    val progress by transition.animateFloat(
        initialValue = 0.1f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bar_progress"
    )
    MimoNotebookBackground(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            MimoNotebookCoverHero()
            Spacer(modifier = Modifier.height(22.dp))
            Text(
                text = subtitle,
                fontFamily = IbmPlexSansArabicFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                color = MutedSlate
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = headline,
                fontFamily = ReadexProFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                color = AcademyNavy
            )
            Spacer(modifier = Modifier.height(24.dp))
            Box(
                modifier = Modifier
                    .width(200.dp)
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(MimoInkBorder)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress)
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(listOf(RoyalBlue, IndigoAccent, AcademyTeal))
                        )
                )
            }
        }
    }
}
