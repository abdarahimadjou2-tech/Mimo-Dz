package com.example.ui.screens.mimo_academy

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.example.teacher.BacStream
import com.example.teacher.BacSubject
import com.example.ui.theme.AcademyBorder
import com.example.ui.theme.AcademyNavy
import com.example.ui.theme.AcademyNavySoft
import com.example.ui.theme.AcademyTeal
import com.example.ui.theme.AcademyTealContainer
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.CardWhite
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueContainer
import com.example.ui.theme.RoyalBlueDark
import com.example.ui.theme.TajawalFontFamily
import com.example.ui.theme.VerifiedGold
import com.example.ui.theme.VerifiedGoldContainer
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit

data class DreamMajorTarget(
    val nameAr: String,
    val emoji: String,
    val recommendedGpa: Float,
    val noteAr: String
)

val ACADEMY_DREAM_MAJORS: List<DreamMajorTarget> = listOf(
    DreamMajorTarget("الطب", "🩺", 16.5f, "معدل تنافسي مرتفع • ركّز على العلوم والفيزياء والرياضيات"),
    DreamMajorTarget("جراحة الأسنان", "🦷", 16.2f, "تخصص طبي مرموق يتطلب ثباتاً فوق 16"),
    DreamMajorTarget("الصيدلة", "💊", 15.8f, "موازنة ذكية بين العلوم والفيزياء والمواد الأساسية"),
    DreamMajorTarget("الإعلام الآلي (ESI)", "💻", 16.0f, "قوة كبيرة في الرياضيات والفيزياء والإنجليزية"),
    DreamMajorTarget("الهندسة المعمارية", "🏛️", 14.5f, "إبداع مع أساس رياضي متين"),
    DreamMajorTarget("المدرسة العليا للأساتذة", "🎓", 14.0f, "مسار ممتاز لضمان التوظيف والتعليم"),
    DreamMajorTarget("العلوم الاقتصادية والتسيير", "📊", 12.5f, "مثالي لشعبة التسيير والرياضيات"),
    DreamMajorTarget("الحقوق والعلوم السياسية", "⚖️", 12.0f, "ركّز على العربية والفلسفة والتاريخ والجغرافيا"),
    DreamMajorTarget("اللغات والترجمة", "🌐", 13.0f, "الامتياز في اللغات الثلاث مفتاح القبول")
)

fun recommendedGpaForMajor(majorName: String): Float? =
    ACADEMY_DREAM_MAJORS.firstOrNull { it.nameAr == majorName }?.recommendedGpa

fun academyDaysUntilBac(): Int {
    val now = Calendar.getInstance()
    val target = Calendar.getInstance().apply {
        set(Calendar.MONTH, Calendar.JUNE)
        set(Calendar.DAY_OF_MONTH, 7)
        set(Calendar.HOUR_OF_DAY, 8)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
    }
    if (target.timeInMillis <= now.timeInMillis) {
        target.add(Calendar.YEAR, 1)
    }
    return TimeUnit.MILLISECONDS.toDays(target.timeInMillis - now.timeInMillis).toInt().coerceAtLeast(1)
}

fun academyArabicDate(): String {
    val fmt = SimpleDateFormat("EEEE d MMMM yyyy", Locale("ar", "DZ"))
    return fmt.format(Calendar.getInstance().time)
}

fun officialSubjectsSorted(stream: BacStream): List<BacSubject> =
    BacSubject.subjectsFor(stream).sortedByDescending { stream.coefficientFor(it) }

/**
 * Clean modern academic surface card with soft hairline border and gentle elevation.
 */
@Composable
fun AcademyCard(
    modifier: Modifier = Modifier,
    containerColor: Color = CardWhite,
    borderColor: Color = AcademyBorder,
    borderWidth: Dp = 1.dp,
    cornerRadius: Dp = 20.dp,
    elevation: Dp = 2.dp,
    onClick: (() -> Unit)? = null,
    testTag: String? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Surface(
        modifier = modifier
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
        shape = shape,
        color = containerColor,
        shadowElevation = elevation,
        border = BorderStroke(borderWidth, borderColor)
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
 * Sleek Midnight Navy / Royal Blue gradient hero banner.
 */
@Composable
fun AcademyHeroBanner(
    modifier: Modifier = Modifier,
    startColor: Color = AcademyNavy,
    endColor: Color = RoyalBlueDark,
    cornerRadius: Dp = 24.dp,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(cornerRadius))
            .background(Brush.linearGradient(listOf(startColor, endColor)))
    ) {
        // Subtle geometric accents
        Canvas(modifier = Modifier.matchParentSize()) {
            drawCircle(
                color = Color.White.copy(alpha = 0.06f),
                radius = size.height * 0.65f,
                center = Offset(size.width * 0.1f, size.height * 0.15f)
            )
            drawCircle(
                color = AcademyTeal.copy(alpha = 0.14f),
                radius = size.height * 0.48f,
                center = Offset(size.width * 0.92f, size.height * 0.92f)
            )
        }
        content()
    }
}

/**
 * Smooth circular Canvas Mastery Ring with percentage centered inside.
 */
@Composable
fun MasteryRing(
    percent: Int,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
    strokeWidth: Dp = 5.5.dp,
    activeColor: Color = AcademyTeal,
    trackColor: Color = Color(0xFFE2E8F0),
    textColor: Color = AcademyNavy,
    fontSize: TextUnit = 13.sp,
    label: String? = null
) {
    val clamped = percent.coerceIn(0, 100)
    val animatedSweep by animateFloatAsState(
        targetValue = (clamped / 100f) * 360f,
        animationSpec = tween(durationMillis = 550),
        label = "mastery_ring_sweep"
    )
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val stroke = strokeWidth.toPx()
            val inset = stroke / 2f
            val arcSize = Size(this.size.width - stroke, this.size.height - stroke)
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            if (animatedSweep > 0.5f) {
                drawArc(
                    color = activeColor,
                    startAngle = -90f,
                    sweepAngle = animatedSweep,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = label ?: "$clamped%",
                color = textColor,
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = fontSize,
                lineHeight = fontSize
            )
        }
    }
}

/**
 * Refined pill badge chip for coefficients, durations, statuses, and alerts.
 */
@Composable
fun AcademyPillBadge(
    text: String,
    backgroundColor: Color = RoyalBlueContainer,
    contentColor: Color = RoyalBlue,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(backgroundColor)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = contentColor,
            fontFamily = CairoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun AcademyPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = RoyalBlue,
    contentColor: Color = Color.White,
    enabled: Boolean = true,
    testTag: String? = null
) {
    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
        shape = RoundedCornerShape(14.dp),
        color = if (enabled) containerColor else Color(0xFFCBD5E1),
        shadowElevation = if (enabled) 2.dp else 0.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = enabled, onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 13.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                color = if (enabled) contentColor else Color(0xFF64748B),
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.5.sp,
                maxLines = 1
            )
        }
    }
}

@Composable
fun AcademyTonalButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = RoyalBlueContainer,
    contentColor: Color = RoyalBlue,
    borderColor: Color = Color.Transparent,
    testTag: String? = null
) {
    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        border = if (borderColor != Color.Transparent) BorderStroke(1.dp, borderColor) else null
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = 14.dp, vertical = 11.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                color = contentColor,
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Clean pill segmented switcher with elevated white active segment.
 */
@Composable
fun AcademySegmentedBar(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    activeColor: Color = RoyalBlue,
    tagPrefix: String = "seg_tab"
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFFE9EEF5))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        options.forEachIndexed { idx, label ->
            val selected = idx == selectedIndex
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .testTag("${tagPrefix}_$idx"),
                shape = RoundedCornerShape(10.dp),
                color = if (selected) CardWhite else Color.Transparent,
                shadowElevation = if (selected) 2.dp else 0.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelect(idx) }
                        .padding(vertical = 9.dp, horizontal = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        color = if (selected) activeColor else MutedSlate,
                        fontFamily = CairoFontFamily,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Original MIMO DZ Mastery Medal tile (replaces competitor's passport stamps).
 */
@Composable
fun MasteryMedalTile(
    title: String,
    subtitle: String,
    accentColor: Color,
    unlocked: Boolean,
    modifier: Modifier = Modifier
) {
    AcademyCard(
        modifier = modifier,
        containerColor = if (unlocked) CardWhite else Color(0xFFF8FAFC),
        borderColor = if (unlocked) accentColor.copy(alpha = 0.45f) else AcademyBorder,
        borderWidth = if (unlocked) 1.4.dp else 1.dp,
        cornerRadius = 16.dp,
        elevation = if (unlocked) 2.dp else 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(if (unlocked) accentColor.copy(alpha = 0.14f) else Color(0xFFE2E8F0)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (unlocked) Icons.Rounded.WorkspacePremium else Icons.Rounded.Lock,
                    contentDescription = title,
                    tint = if (unlocked) accentColor else MutedSlate,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = if (unlocked) AcademyNavy else MutedSlate,
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    color = MutedSlate,
                    fontFamily = TajawalFontFamily,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (unlocked) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "مفتوح",
                    tint = AcademyTeal,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun SectionHeaderRow(
    title: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            color = AcademyNavy,
            fontFamily = CairoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )
        if (!actionLabel.isNullOrBlank() && onActionClick != null) {
            Text(
                text = actionLabel,
                color = RoyalBlue,
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.5.sp,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onActionClick)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
fun StatSummaryPill(
    value: String,
    label: String,
    accent: Color = RoyalBlue,
    bg: Color = RoyalBlueContainer,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(bg)
            .padding(vertical = 10.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = value,
            color = accent,
            fontFamily = CairoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            textAlign = TextAlign.Center
        )
        Text(
            text = label,
            color = AcademyNavy.copy(alpha = 0.78f),
            fontFamily = TajawalFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 10.5.sp,
            maxLines = 1,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun AcademyStatusBanner(
    title: String,
    subtitle: String,
    accent: Color = VerifiedGold,
    bg: Color = VerifiedGoldContainer,
    leadingEmoji: String = "💡",
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(bg)
            .border(1.dp, accent.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
            .padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(leadingEmoji, fontSize = 18.sp)
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                color = AcademyNavy,
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
            Text(
                text = subtitle,
                color = AcademyNavy.copy(alpha = 0.85f),
                fontFamily = TajawalFontFamily,
                fontSize = 12.5.sp,
                lineHeight = 19.sp
            )
        }
    }
}

@Composable
fun AcademySpacerH(dp: Dp) = Spacer(Modifier.height(dp))

@Composable
fun AcademySpacerW(dp: Dp) = Spacer(Modifier.width(dp))

@Composable
fun AcademyEmptyStateCard(
    title: String,
    message: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    AcademyCard(containerColor = CardWhite) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                color = AcademyNavy,
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                textAlign = TextAlign.Center
            )
            Text(
                text = message,
                color = MutedSlate,
                fontFamily = TajawalFontFamily,
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )
            if (!actionLabel.isNullOrBlank() && onAction != null) {
                AcademySpacerH(4.dp)
                AcademyPrimaryButton(text = actionLabel, onClick = onAction)
            }
        }
    }
}

@Composable
fun StreamChipHeaderPill(
    stream: BacStream,
    wilayaName: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(Color.White.copy(alpha = 0.16f))
            .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(text = stream.emoji, fontSize = 13.sp)
        Text(
            text = "${stream.labelAr} • $wilayaName",
            color = Color.White,
            fontFamily = CairoFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.5.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
