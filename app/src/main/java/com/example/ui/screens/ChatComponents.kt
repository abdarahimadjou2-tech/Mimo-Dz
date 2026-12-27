package com.example.ui.screens

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Reply
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DividerGray
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.IndigoAccent
import com.example.ui.theme.InputBackground
import com.example.ui.theme.MimoInkBorder
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.ObsidianNavy
import com.example.ui.theme.ReadexProFontFamily
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueContainer
import com.example.ui.theme.RoyalBlueDark
import com.example.ui.theme.SlateText
import com.example.ui.theme.UserAvatar
import com.example.ui.theme.VerifiedGold
import com.example.ui.theme.VerifiedTeacherBadge
import com.example.util.ImageCompressionPreset
import com.example.util.VoiceRecorderController
import com.example.util.compressImageWithStats
import com.example.util.recompressBase64Image
import com.example.util.rememberAsyncBase64Bitmap
import kotlinx.coroutines.launch

private val IgIncomingBubble = CardWhite
private val IgOutgoingStart = RoyalBlue
private val IgOutgoingEnd = IndigoAccent
private val IgHeartRed = Color(0xFFFF3040)
private val IgQuickEmojis = listOf("❤️", "😂", "😮", "👏", "🙏", "🔥")
private val VoiceWaveformBars = listOf(0.35f, 0.72f, 0.48f, 0.92f, 0.62f, 0.80f, 0.38f, 0.96f, 0.56f, 0.86f, 0.44f, 0.76f, 0.52f, 0.88f, 0.40f, 0.68f)

data class PendingChatReply(
    val messageId: String,
    val authorName: String,
    val preview: String
)

@Composable
fun MessengerTopBarHeader(
    title: String,
    subtitle: String,
    icon: ImageVector? = null,
    avatarName: String? = null,
    avatarBase64: String = "",
    isOnline: Boolean = false,
    isVerifiedTeacher: Boolean = false,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(modifier = Modifier.size(40.dp)) {
            if (avatarName != null) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .border(
                            width = 2.dp,
                            brush = Brush.linearGradient(listOf(IgOutgoingStart, IgOutgoingEnd, EmeraldGreen)),
                            shape = CircleShape
                        )
                        .padding(2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    UserAvatar(
                        fullName = avatarName,
                        isTeacher = isVerifiedTeacher,
                        size = 34.dp,
                        avatarBase64 = avatarBase64
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(listOf(IgOutgoingStart, IgOutgoingEnd, EmeraldGreen))
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (icon != null) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
            if (isOnline || icon != null) {
                Box(
                    modifier = Modifier
                        .size(11.dp)
                        .align(Alignment.BottomEnd)
                        .clip(CircleShape)
                        .background(EmeraldGreen)
                        .border(2.dp, CardWhite, CircleShape)
                )
            }
        }
        Column(modifier = Modifier.weight(1f, fill = false)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = SlateText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (isVerifiedTeacher) {
                    Icon(
                        imageVector = Icons.Filled.Verified,
                        contentDescription = "أستاذ موثق",
                        tint = VerifiedGold,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MutedSlate,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun InstagramChatBubble(
    authorName: String,
    isVerifiedTeacher: Boolean,
    wilayaOrRole: String,
    content: String,
    timestampLabel: String,
    isMine: Boolean,
    reportButtonTag: String,
    onReportClick: () -> Unit,
    modifier: Modifier = Modifier,
    imageBase64: String = "",
    authorAvatarBase64: String = "",
    isAuthorOnline: Boolean = false,
    replyToAuthorName: String = "",
    replyToPreview: String = "",
    reactions: Map<String, String> = emptyMap(),
    showAvatarAndHeader: Boolean = true,
    onAuthorClick: (() -> Unit)? = null,
    onImagePreview: ((imageBase64: String, title: String) -> Unit)? = null,
    onReact: ((String) -> Unit)? = null,
    onReplyClick: (() -> Unit)? = null,
    onDeleteClick: (() -> Unit)? = null,
    onReportImage: (() -> Unit)? = null,
    audioBase64: String = "",
    audioDurationSec: Long = 0L,
    isPlayingVoice: Boolean = false,
    voiceProgress: Float = 0f,
    onPlayToggleVoice: (() -> Unit)? = null
) {
    val context = LocalContext.current
    var showActionDialog by remember { mutableStateOf(false) }
    val decodedBitmap = rememberAsyncBase64Bitmap(imageBase64, maxDecodeDim = 560)
    val isPureHeart = remember(content, imageBase64, audioBase64, replyToPreview) {
        content.trim() == "❤️" && imageBase64.isBlank() && audioBase64.isBlank() && replyToPreview.isBlank()
    }

    val groupedReactions = remember(reactions) {
        reactions.values.groupingBy { it }.eachCount().entries.toList()
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Bottom
    ) {
        if (!isMine) {
            if (showAvatarAndHeader) {
                UserAvatar(
                    fullName = authorName,
                    isTeacher = isVerifiedTeacher,
                    size = 30.dp,
                    avatarBase64 = authorAvatarBase64,
                    online = isAuthorOnline,
                    onClick = onAuthorClick
                )
            } else {
                Spacer(modifier = Modifier.width(30.dp))
            }
            Spacer(modifier = Modifier.width(8.dp))
        }

        Column(
            horizontalAlignment = if (isMine) Alignment.End else Alignment.Start,
            modifier = Modifier.widthIn(max = 285.dp)
        ) {
            if (!isMine && showAvatarAndHeader && authorName.isNotBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier
                        .padding(start = 6.dp, bottom = 3.dp)
                        .then(if (onAuthorClick != null) Modifier.clickable(onClick = onAuthorClick) else Modifier)
                ) {
                    Text(
                        text = authorName,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = SlateText
                    )
                    if (isVerifiedTeacher) {
                        VerifiedTeacherBadge(subject = "")
                    }
                    if (wilayaOrRole.isNotBlank()) {
                        Text(
                            text = "• $wilayaOrRole",
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedSlate,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Quoted reply preview snippet above bubble (Instagram style)
            if (replyToPreview.isNotBlank()) {
                Surface(
                    color = InputBackground,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.padding(bottom = 3.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(2.5.dp)
                                .height(22.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(IgOutgoingStart)
                        )
                        Column {
                            if (replyToAuthorName.isNotBlank()) {
                                Text(
                                    text = "رداً على $replyToAuthorName",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = RoyalBlue,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = replyToPreview,
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedSlate,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (isMine) {
                    IconButton(
                        onClick = onReportClick,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag(reportButtonTag)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Flag,
                            contentDescription = "إبلاغ",
                            tint = MutedSlate.copy(alpha = 0.45f),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                val bubbleShape = if (isMine) {
                    RoundedCornerShape(
                        topStart = 20.dp,
                        topEnd = 20.dp,
                        bottomStart = 20.dp,
                        bottomEnd = if (showAvatarAndHeader) 5.dp else 20.dp
                    )
                } else {
                    RoundedCornerShape(
                        topStart = 20.dp,
                        topEnd = 20.dp,
                        bottomStart = if (showAvatarAndHeader) 5.dp else 20.dp,
                        bottomEnd = 20.dp
                    )
                }

                if (isPureHeart) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .combinedClickable(
                                onClick = {},
                                onDoubleClick = { onReact?.invoke("❤️") },
                                onLongClick = { showActionDialog = true }
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(text = "❤️", fontSize = 36.sp)
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .clip(bubbleShape)
                            .then(
                                if (isMine) {
                                    Modifier.background(Brush.linearGradient(listOf(IgOutgoingStart, IgOutgoingEnd)))
                                } else {
                                    Modifier
                                        .background(IgIncomingBubble)
                                        .border(1.dp, MimoInkBorder, bubbleShape)
                                }
                            )
                            .combinedClickable(
                                onClick = {
                                    if (decodedBitmap != null && imageBase64.isNotBlank() && onImagePreview != null) {
                                        onImagePreview(imageBase64, authorName)
                                    }
                                },
                                onDoubleClick = { onReact?.invoke("❤️") },
                                onLongClick = { showActionDialog = true }
                            )
                    ) {
                        Column(
                            modifier = Modifier.padding(
                                horizontal = if (decodedBitmap != null && content.isBlank()) 4.dp else 13.dp,
                                vertical = if (decodedBitmap != null && content.isBlank()) 4.dp else 9.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            if (decodedBitmap != null) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(15.dp))
                                        .clickable {
                                            onImagePreview?.invoke(imageBase64, authorName)
                                        }
                                ) {
                                    Image(
                                        bitmap = decodedBitmap,
                                        contentDescription = "صورة في المحادثة",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 120.dp, max = 230.dp)
                                    )
                                    Surface(
                                        color = Color.Black.copy(alpha = 0.56f),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.ZoomIn,
                                                contentDescription = "معاينة وتنزيل",
                                                tint = Color.White,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Text(
                                                text = "معاينة / تنزيل",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White
                                            )
                                        }
                                    }
                                }
                            }

                            if (audioBase64.isNotBlank()) {
                                val sec = audioDurationSec.coerceIn(1L, 60L)
                                Surface(
                                    color = if (isMine) Color.White.copy(alpha = 0.16f) else CardWhite,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 8.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Surface(
                                            color = if (isMine) Color.White else RoyalBlue,
                                            shape = CircleShape,
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            IconButton(
                                                onClick = { onPlayToggleVoice?.invoke() },
                                                modifier = Modifier.testTag("${reportButtonTag}_voice_play")
                                            ) {
                                                Icon(
                                                    imageVector = if (isPlayingVoice) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                                    contentDescription = if (isPlayingVoice) "إيقاف الصوت" else "تشغيل الرسالة الصوتية",
                                                    tint = if (isMine) RoyalBlue else Color.White,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                            }
                                        }
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Filled.GraphicEq,
                                                        contentDescription = null,
                                                        tint = if (isMine) Color.White else EmeraldGreen,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                    Text(
                                                        text = "رسالة صوتية",
                                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                        color = if (isMine) Color.White else SlateText
                                                    )
                                                }
                                                Text(
                                                    text = "${sec}ث",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (isMine) Color.White.copy(alpha = 0.85f) else MutedSlate
                                                )
                                            }
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(18.dp),
                                                horizontalArrangement = Arrangement.spacedBy(2.5.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                val progressRatio = if (isPlayingVoice) voiceProgress.coerceIn(0.05f, 1f) else 0f
                                                VoiceWaveformBars.forEachIndexed { idx, amp ->
                                                    val barFraction = (idx + 1).toFloat() / VoiceWaveformBars.size
                                                    val filled = progressRatio >= barFraction
                                                    val barColor = when {
                                                        isMine && filled -> Color.White
                                                        isMine -> Color.White.copy(alpha = 0.35f)
                                                        filled -> EmeraldGreen
                                                        else -> MimoInkBorder
                                                    }
                                                    Box(
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .height((16f * amp).dp.coerceAtLeast(4.dp))
                                                            .clip(RoundedCornerShape(2.dp))
                                                            .background(barColor)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            if (content.isNotBlank()) {
                                Text(
                                    text = content,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = if (isMine) Color.White else SlateText
                                )
                            }

                            Text(
                                text = timestampLabel,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = if (isMine) Color.White.copy(alpha = 0.78f) else MutedSlate,
                                modifier = Modifier
                                    .padding(horizontal = if (decodedBitmap != null && content.isBlank()) 6.dp else 0.dp)
                                    .align(if (isMine) Alignment.End else Alignment.Start)
                            )
                        }
                    }
                }

                if (!isMine) {
                    IconButton(
                        onClick = onReportClick,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag(reportButtonTag)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Flag,
                            contentDescription = "إبلاغ",
                            tint = MutedSlate.copy(alpha = 0.65f),
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }

            // Floating Instagram reaction pills row
            if (groupedReactions.isNotEmpty()) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(top = 3.dp, start = 4.dp, end = 4.dp)
                ) {
                    groupedReactions.forEach { (emoji, count) ->
                        Surface(
                            color = CardWhite,
                            shape = RoundedCornerShape(14.dp),
                            shadowElevation = 1.dp,
                            modifier = Modifier
                                .border(0.8.dp, DividerGray, RoundedCornerShape(14.dp))
                                .clickable { onReact?.invoke(emoji) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(text = emoji, fontSize = 13.sp)
                                if (count > 1) {
                                    Text(
                                        text = count.toString(),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = SlateText
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showActionDialog) {
        Dialog(onDismissRequest = { showActionDialog = false }) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = CardWhite,
                shadowElevation = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Quick emoji bar
                    if (onReact != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            IgQuickEmojis.forEach { emoji ->
                                Surface(
                                    color = InputBackground,
                                    shape = CircleShape,
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clickable {
                                            onReact(emoji)
                                            showActionDialog = false
                                        }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(text = emoji, fontSize = 20.sp)
                                    }
                                }
                            }
                        }
                        HorizontalDivider(color = DividerGray)
                    }

                    if (onReplyClick != null) {
                        ChatActionSheetRow(
                            icon = Icons.AutoMirrored.Filled.Reply,
                            label = "رد على الرسالة",
                            tint = RoyalBlue
                        ) {
                            showActionDialog = false
                            onReplyClick()
                        }
                    }

                    if (content.isNotBlank()) {
                        ChatActionSheetRow(
                            icon = Icons.Filled.ContentCopy,
                            label = "نسخ النص",
                            tint = SlateText
                        ) {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("MIMO DZ Message", content))
                            Toast.makeText(context, "تم نسخ الرسالة", Toast.LENGTH_SHORT).show()
                            showActionDialog = false
                        }
                    }

                    if (decodedBitmap != null && imageBase64.isNotBlank() && onImagePreview != null) {
                        ChatActionSheetRow(
                            icon = Icons.Filled.ZoomIn,
                            label = "معاينة وتنزيل الصورة",
                            tint = EmeraldGreen
                        ) {
                            showActionDialog = false
                            onImagePreview(imageBase64, authorName)
                        }
                    }

                    if (isMine && onDeleteClick != null) {
                        ChatActionSheetRow(
                            icon = Icons.Filled.DeleteOutline,
                            label = "إلغاء الإرسال (حذف)",
                            tint = DangerRed
                        ) {
                            showActionDialog = false
                            onDeleteClick()
                        }
                    }

                    if (decodedBitmap != null && imageBase64.isNotBlank() && onReportImage != null) {
                        ChatActionSheetRow(
                            icon = Icons.Outlined.Flag,
                            label = "الإبلاغ عن الصورة",
                            tint = DangerRed,
                            modifier = Modifier.testTag("chat_action_report_image")
                        ) {
                            showActionDialog = false
                            onReportImage()
                        }
                    }

                    ChatActionSheetRow(
                        icon = Icons.Outlined.Flag,
                        label = "إبلاغ الإدارة",
                        tint = MutedSlate,
                        modifier = Modifier.testTag("chat_action_report_msg")
                    ) {
                        showActionDialog = false
                        onReportClick()
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatActionSheetRow(
    icon: ImageVector,
    label: String,
    tint: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(imageVector = icon, contentDescription = label, tint = tint, modifier = Modifier.size(20.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
            color = tint
        )
    }
}

@Composable
fun MessengerChatComposer(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    inputTag: String,
    sendButtonTag: String,
    onSend: () -> Unit,
    onQuickLike: () -> Unit,
    modifier: Modifier = Modifier,
    selectedImageBase64: String = "",
    onImageSelected: ((String) -> Unit)? = null,
    replyTarget: PendingChatReply? = null,
    onClearReply: (() -> Unit)? = null,
    onSendVoice: ((audioBase64: String, durationSec: Long) -> Unit)? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var encodingImage by remember { mutableStateOf(false) }
    var compressionPreset by remember { mutableStateOf(ImageCompressionPreset.BALANCED) }
    var compressionSummary by remember { mutableStateOf("") }
    val pendingBitmap = rememberAsyncBase64Bitmap(selectedImageBase64)

    val voiceRecorder = remember(context) { VoiceRecorderController(context.applicationContext) }
    var isRecordingVoice by remember { mutableStateOf(false) }
    var recordingSec by remember { mutableLongStateOf(0L) }
    var recordingAmp by remember { mutableFloatStateOf(0.15f) }

    DisposableEffect(voiceRecorder) {
        onDispose {
            voiceRecorder.stopAndDiscard()
        }
    }

    LaunchedEffect(isRecordingVoice) {
        if (!isRecordingVoice) {
            recordingSec = 0L
            recordingAmp = 0.15f
            return@LaunchedEffect
        }
        while (isRecordingVoice) {
            recordingSec = voiceRecorder.elapsedSeconds()
            recordingAmp = voiceRecorder.currentAmplitudeNormalized()
            if (recordingSec >= 34L) {
                isRecordingVoice = false
                val res = voiceRecorder.stopAndEncode()
                res.onSuccess { clip ->
                    onSendVoice?.invoke(clip.audioBase64, clip.durationSec)
                }.onFailure { err ->
                    Toast.makeText(context, err.localizedMessage ?: "تعذر حفظ الرسالة الصوتية", Toast.LENGTH_SHORT).show()
                }
                break
            }
            delay(180L)
        }
    }

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            voiceRecorder.startRecording()
                .onSuccess { isRecordingVoice = true }
                .onFailure {
                    Toast.makeText(context, "تعذر بدء التسجيل الصوتي", Toast.LENGTH_SHORT).show()
                }
        } else {
            Toast.makeText(context, "يرجى السماح بصلاحية الميكروفون لإرسال رسالة صوتية", Toast.LENGTH_SHORT).show()
        }
    }

    fun beginVoiceRecording() {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            voiceRecorder.startRecording()
                .onSuccess { isRecordingVoice = true }
                .onFailure {
                    Toast.makeText(context, "تعذر بدء التسجيل الصوتي", Toast.LENGTH_SHORT).show()
                }
        } else {
            audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null && onImageSelected != null) {
            encodingImage = true
            scope.launch {
                val res = compressImageWithStats(context, uri, compressionPreset)
                encodingImage = false
                if (res != null && res.base64.isNotBlank()) {
                    compressionSummary = res.formattedSummaryAr()
                    onImageSelected(res.base64)
                } else {
                    Toast.makeText(context, "تعذر تجهيز الصورة، اختر صورة أصغر", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    Surface(
        color = CardWhite,
        shadowElevation = 4.dp,
        modifier = modifier
            .fillMaxWidth()
            .imePadding()
            .navigationBarsPadding()
    ) {
        Column {
            HorizontalDivider(color = DividerGray)

            if (replyTarget != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(RoyalBlueContainer.copy(alpha = 0.45f))
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "الرد على ${replyTarget.authorName}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = RoyalBlue,
                            maxLines = 1
                        )
                        Text(
                            text = replyTarget.preview,
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedSlate,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = { onClearReply?.invoke() },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "إلغاء الرد",
                            tint = MutedSlate,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            if (pendingBitmap != null && onImageSelected != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(modifier = Modifier.size(62.dp)) {
                        Image(
                            bitmap = pendingBitmap,
                            contentDescription = "معاينة الصورة المرفقة",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(62.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                        Surface(
                            color = Color.Black.copy(alpha = 0.65f),
                            shape = CircleShape,
                            modifier = Modifier
                                .size(22.dp)
                                .align(Alignment.TopEnd)
                                .clickable {
                                    compressionSummary = ""
                                    onImageSelected("")
                                }
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "إزالة الصورة",
                                tint = Color.White,
                                modifier = Modifier.padding(4.dp)
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = compressionSummary.ifBlank { "صورة جاهزة للإرسال" },
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = EmeraldGreen,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                color = if (compressionPreset == ImageCompressionPreset.HIGH_SAVING) {
                                    EmeraldGreen.copy(alpha = 0.16f)
                                } else {
                                    InputBackground
                                },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .clickable {
                                        if (!encodingImage) {
                                            val nextPreset = if (compressionPreset == ImageCompressionPreset.BALANCED) {
                                                ImageCompressionPreset.HIGH_SAVING
                                            } else {
                                                ImageCompressionPreset.BALANCED
                                            }
                                            compressionPreset = nextPreset
                                            if (nextPreset == ImageCompressionPreset.HIGH_SAVING) {
                                                encodingImage = true
                                                scope.launch {
                                                    val res = recompressBase64Image(selectedImageBase64, nextPreset)
                                                    encodingImage = false
                                                    if (res != null) {
                                                        compressionSummary = res.formattedSummaryAr()
                                                        onImageSelected(res.base64)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    .testTag("${inputTag}_high_compress_toggle")
                            ) {
                                Text(
                                    text = if (compressionPreset == ImageCompressionPreset.HIGH_SAVING) {
                                        "ضغط فائق مفعّل"
                                    } else {
                                        "تفعيل ضغط فائق"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (compressionPreset == ImageCompressionPreset.HIGH_SAVING) {
                                        EmeraldGreen
                                    } else {
                                        RoyalBlue
                                    },
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (isRecordingVoice && onSendVoice != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = DangerRed.copy(alpha = 0.12f),
                        shape = CircleShape,
                        modifier = Modifier.size(48.dp)
                    ) {
                        IconButton(
                            onClick = {
                                isRecordingVoice = false
                                voiceRecorder.stopAndDiscard()
                            },
                            modifier = Modifier.testTag("${inputTag}_cancel_voice")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DeleteOutline,
                                contentDescription = "إلغاء التسجيل الصوتي",
                                tint = DangerRed,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Surface(
                        color = DangerRed.copy(alpha = 0.08f),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(DangerRed)
                            )
                            Text(
                                text = "جاري التسجيل... 0:${recordingSec.toString().padStart(2, '0')}",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = DangerRed
                            )
                            LinearProgressIndicator(
                                progress = { recordingAmp },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = DangerRed,
                                trackColor = DangerRed.copy(alpha = 0.2f)
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(EmeraldGreen, RoyalBlue)))
                    ) {
                        IconButton(
                            onClick = {
                                isRecordingVoice = false
                                scope.launch {
                                    voiceRecorder.stopAndEncode()
                                        .onSuccess { clip ->
                                            onSendVoice(clip.audioBase64, clip.durationSec)
                                        }
                                        .onFailure { err ->
                                            Toast.makeText(
                                                context,
                                                err.localizedMessage ?: "تعذر حفظ الرسالة الصوتية",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                }
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("${sendButtonTag}_voice")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "إرسال الرسالة الصوتية",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = InputBackground,
                        shape = RoundedCornerShape(26.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 6.dp)
                        ) {
                            if (onImageSelected != null) {
                                Surface(
                                    color = IgOutgoingStart.copy(alpha = 0.14f),
                                    shape = CircleShape,
                                    modifier = Modifier.size(38.dp)
                                ) {
                                    IconButton(
                                        onClick = {
                                            if (!encodingImage) {
                                                imagePicker.launch(
                                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                )
                                            }
                                        },
                                        modifier = Modifier.testTag("${inputTag}_photo")
                                    ) {
                                        if (encodingImage) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(16.dp),
                                                strokeWidth = 2.dp,
                                                color = IgOutgoingStart
                                            )
                                        } else {
                                            Icon(
                                                imageVector = Icons.Filled.PhotoLibrary,
                                                contentDescription = "إرفاق صورة",
                                                tint = IgOutgoingStart,
                                                modifier = Modifier.size(19.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            TextField(
                                value = value,
                                onValueChange = onValueChange,
                                placeholder = {
                                    Text(
                                        text = placeholder,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MutedSlate
                                    )
                                },
                                maxLines = 4,
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent,
                                    focusedIndicatorColor = Color.Transparent,
                                    unfocusedIndicatorColor = Color.Transparent,
                                    focusedTextColor = SlateText,
                                    unfocusedTextColor = SlateText
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag(inputTag)
                            )
                        }
                    }

                    if (value.isBlank() && selectedImageBase64.isBlank()) {
                        if (onSendVoice != null) {
                            Surface(
                                color = EmeraldGreen.copy(alpha = 0.14f),
                                shape = CircleShape,
                                modifier = Modifier.size(48.dp)
                            ) {
                                IconButton(
                                    onClick = { beginVoiceRecording() },
                                    modifier = Modifier.testTag("${inputTag}_voice_record")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Mic,
                                        contentDescription = "تسجيل رسالة صوتية",
                                        tint = EmeraldGreen,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                        Surface(
                            color = IgHeartRed.copy(alpha = 0.11f),
                            shape = CircleShape,
                            modifier = Modifier.size(48.dp)
                        ) {
                            IconButton(
                                onClick = onQuickLike,
                                modifier = Modifier.testTag("${sendButtonTag}_like")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Favorite,
                                    contentDescription = "إرسال قلب سريع",
                                    tint = IgHeartRed,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(IgOutgoingStart, IgOutgoingEnd)))
                        ) {
                            IconButton(
                                onClick = onSend,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag(sendButtonTag)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Send,
                                    contentDescription = "إرسال",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
