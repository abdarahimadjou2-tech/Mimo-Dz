package com.example.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AlgerianData
import com.example.util.rememberAsyncBase64Bitmap
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun MimoDzLogo(
    modifier: Modifier = Modifier,
    iconSize: Dp = 36.dp,
    showText: Boolean = true,
    compact: Boolean = false
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 10.dp)
    ) {
        Canvas(modifier = Modifier.size(iconSize)) {
            val w = size.width
            val h = size.height

            // Rounded Royal Blue tile base
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(RoyalBlue, Color(0xFF1256B8))
                ),
                topLeft = Offset.Zero,
                size = Size(w, h),
                cornerRadius = CornerRadius(w * 0.26f, w * 0.26f)
            )

            // Graduation cap diamond top
            val capPath = Path().apply {
                moveTo(w * 0.50f, h * 0.19f)
                lineTo(w * 0.84f, h * 0.37f)
                lineTo(w * 0.50f, h * 0.54f)
                lineTo(w * 0.16f, h * 0.37f)
                close()
            }
            drawPath(capPath, color = Color.White)

            // Cap tassel
            drawLine(
                color = Color.White,
                start = Offset(w * 0.78f, h * 0.39f),
                end = Offset(w * 0.78f, h * 0.62f),
                strokeWidth = w * 0.055f,
                cap = StrokeCap.Round
            )
            drawCircle(
                color = EmeraldGreen,
                radius = w * 0.05f,
                center = Offset(w * 0.78f, h * 0.64f)
            )

            // Cap base / chat node arc
            val basePath = Path().apply {
                moveTo(w * 0.28f, h * 0.49f)
                lineTo(w * 0.28f, h * 0.68f)
                quadraticTo(w * 0.50f, h * 0.84f, w * 0.70f, h * 0.68f)
                lineTo(w * 0.70f, h * 0.49f)
            }
            drawPath(
                path = basePath,
                color = Color.White,
                style = Stroke(
                    width = w * 0.075f,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )

            // Emerald network/chat node inside
            drawCircle(
                color = EmeraldGreen,
                radius = w * 0.12f,
                center = Offset(w * 0.49f, h * 0.59f)
            )
            drawCircle(
                color = Color.White,
                radius = w * 0.045f,
                center = Offset(w * 0.49f, h * 0.59f)
            )
            // Subtle crisp border for refined global icon presence
            drawRoundRect(
                color = RoyalBlueDark.copy(alpha = 0.22f),
                topLeft = Offset.Zero,
                size = Size(w, h),
                cornerRadius = CornerRadius(w * 0.26f, w * 0.26f),
                style = Stroke(width = w * 0.035f)
            )
        }

        if (showText) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "MIMO",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = ReadexProFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = if (compact) 19.sp else 25.sp,
                            letterSpacing = (-0.2).sp
                        ),
                        color = AcademyNavy
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "DZ",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = ReadexProFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = if (compact) 19.sp else 25.sp,
                            letterSpacing = 0.2.sp
                        ),
                        color = RoyalBlue
                    )
                }
            }
        }
    }
}

@Composable
fun VerifiedTeacherBadge(
    subject: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = VerifiedGoldContainer,
        shape = RoundedCornerShape(20.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Verified,
                contentDescription = "أستاذ موثق",
                tint = VerifiedGold,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = if (subject.isNotBlank()) "أستاذ $subject" else "أستاذ موثق",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = Color(0xFF92400E)
            )
        }
    }
}

@Composable
fun UserAvatar(
    fullName: String,
    isTeacher: Boolean,
    size: Dp = 44.dp,
    avatarBase64: String = "",
    online: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val initials = remember(fullName) {
        fullName.trim().split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .mapNotNull { it.firstOrNull()?.toString() }
            .joinToString("")
            .ifBlank { "م" }
    }
    val avatarDecodePx = remember(size) { (size.value * 3f).toInt().coerceIn(96, 256) }
    val avatarBitmap = rememberAsyncBase64Bitmap(avatarBase64, maxDecodeDim = avatarDecodePx)
    val gradient = if (isTeacher) {
        Brush.linearGradient(listOf(EmeraldGreen, Color(0xFF059669)))
    } else {
        Brush.linearGradient(listOf(RoyalBlue, RoyalBlueDark))
    }

    Box(
        modifier = Modifier
            .size(size)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(gradient),
            contentAlignment = Alignment.Center
        ) {
            if (avatarBitmap != null) {
                Image(
                    bitmap = avatarBitmap,
                    contentDescription = "صورة $fullName",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(size)
                )
            } else {
                Text(
                    text = initials,
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = (size.value * 0.36f).sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
        if (online) {
            val dotSize = (size.value * 0.27f).coerceIn(9f, 16f).dp
            Box(
                modifier = Modifier
                    .size(dotSize)
                    .align(Alignment.BottomEnd)
                    .clip(CircleShape)
                    .background(EmeraldGreen)
                    .border(1.8.dp, Color.White, CircleShape)
            )
        }
    }
}

@Composable
fun ReportModalDialog(
    targetPreview: String,
    onDismiss: () -> Unit,
    onSubmit: (reason: String, details: String) -> Unit
) {
    var selectedReason by remember { mutableStateOf(AlgerianData.reportReasons.first()) }
    var details by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "الإبلاغ عن محتوى مخالف",
                style = MaterialTheme.typography.titleLarge,
                color = DangerRed
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (targetPreview.isNotBlank()) {
                    Surface(
                        color = InputBackground,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = targetPreview.take(100),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedSlate,
                            modifier = Modifier.padding(10.dp),
                            maxLines = 2
                        )
                    }
                }
                Text(
                    text = "اختر سبب الإبلاغ:",
                    style = MaterialTheme.typography.labelLarge
                )
                AlgerianData.reportReasons.forEach { reason ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { selectedReason = reason }
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedReason == reason,
                            onClick = { selectedReason = reason }
                        )
                        Text(
                            text = reason,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                OutlinedTextField(
                    value = details,
                    onValueChange = { if (it.length <= 300) details = it },
                    label = { Text("تفاصيل إضافية (اختياري)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("report_details_input"),
                    maxLines = 3
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(selectedReason, details) },
                colors = ButtonDefaults.buttonColors(containerColor = DangerRed),
                modifier = Modifier.testTag("confirm_report_button")
            ) {
                Text("إرسال البلاغ")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        }
    )
}

private val dateFormatThreadLocal = object : ThreadLocal<SimpleDateFormat>() {
    override fun initialValue(): SimpleDateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
}

private val timeFormatThreadLocal = object : ThreadLocal<SimpleDateFormat>() {
    override fun initialValue(): SimpleDateFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
}

fun formatTimestampAr(timestamp: Timestamp?): String {
    if (timestamp == null) return "الآن"
    val diffMs = System.currentTimeMillis() - timestamp.toDate().time
    val mins = diffMs / 60_000L
    val hours = mins / 60L
    val days = hours / 24L
    return when {
        mins < 1 -> "الآن"
        mins < 60 -> "منذ $mins د"
        hours < 24 -> "منذ $hours س"
        days < 7 -> "منذ $days ي"
        else -> dateFormatThreadLocal.get()?.format(timestamp.toDate()) ?: ""
    }
}

fun formatChatTimeAr(timestamp: Timestamp?): String {
    if (timestamp == null) return "الآن"
    return timeFormatThreadLocal.get()?.format(timestamp.toDate()) ?: "الآن"
}
