package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Reply
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.ChallengeMessage
import com.example.model.ChallengeRoom
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DangerRedContainer
import com.example.ui.theme.DividerGray
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldGreenContainer
import com.example.ui.theme.InputBackground
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueContainer
import com.example.ui.theme.SlateText
import com.example.ui.theme.UserAvatar
import com.example.ui.theme.VerifiedGold
import com.example.ui.theme.formatTimestampAr
import com.example.util.rememberAsyncBase64Bitmap

private val ChallengeQuickEmojis = listOf("❤️", "👏", "🔥", "💡", "✅")

@Composable
fun ChallengeLiveStageStrip(
    room: ChallengeRoom,
    autoplayVoice: Boolean,
    onToggleAutoplayVoice: () -> Unit,
    onAuthorClick: (String) -> Unit
) {
    val pulse = rememberInfiniteTransition(label = "stage_speaker_pulse")
    val pulseScale by pulse.animateFloat(
        initialValue = 1f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "speaker_pulse"
    )

    Surface(
        color = CardWhite,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, DividerGray, RoundedCornerShape(14.dp))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.GraphicEq,
                        contentDescription = null,
                        tint = EmeraldGreen,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (room.activeSpeakerName.isNotBlank()) {
                            "${room.activeSpeakerName} يتحدث الآن"
                        } else {
                            "المنصة (${room.speakerIds.size} متحدث)"
                        },
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (room.activeSpeakerName.isNotBlank()) EmeraldGreen else SlateText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = InputBackground,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Visibility,
                                contentDescription = null,
                                tint = MutedSlate,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "${room.viewerIds.size}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MutedSlate
                            )
                        }
                    }

                    Surface(
                        onClick = onToggleAutoplayVoice,
                        color = if (autoplayVoice) RoyalBlueContainer else InputBackground,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("toggle_autoplay_voice")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = if (autoplayVoice) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                                contentDescription = "التشغيل التلقائي للصوت",
                                tint = if (autoplayVoice) RoyalBlue else MutedSlate,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (autoplayVoice) "صوت تلقائي" else "صامت",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = if (autoplayVoice) RoyalBlue else MutedSlate
                            )
                        }
                    }
                }
            }

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(horizontal = 2.dp)
            ) {
                items(room.speakerIds, key = { "stage_$it" }) { uid ->
                    val name = room.participantNames[uid].orEmpty()
                        .ifBlank { if (uid == room.hostId) room.hostName else "مشارك" }
                    val isHost = uid == room.hostId
                    val isSpeaking = uid == room.activeSpeakerUid
                    val isMuted = room.micLockedAll || (uid in room.mutedSpeakerIds)
                    val verified = room.participantVerified[uid] == true

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                        modifier = Modifier
                            .width(58.dp)
                            .clickable { onAuthorClick(uid) }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (isSpeaking) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .scale(pulseScale)
                                        .clip(CircleShape)
                                        .background(EmeraldGreen.copy(alpha = 0.28f))
                                )
                            }
                            UserAvatar(
                                fullName = name,
                                isTeacher = verified,
                                size = 38.dp,
                                online = isSpeaking
                            )
                            if (isHost) {
                                Surface(
                                    color = VerifiedGold,
                                    shape = CircleShape,
                                    modifier = Modifier
                                        .size(15.dp)
                                        .align(Alignment.TopStart)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Star,
                                        contentDescription = "صاحب الغرفة",
                                        tint = Color.White,
                                        modifier = Modifier.padding(2.dp)
                                    )
                                }
                            }
                            if (isMuted) {
                                Surface(
                                    color = DangerRed,
                                    shape = CircleShape,
                                    modifier = Modifier
                                        .size(15.dp)
                                        .align(Alignment.BottomEnd)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.MicOff,
                                        contentDescription = "المايك مقفول",
                                        tint = Color.White,
                                        modifier = Modifier.padding(2.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = name,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSpeaking) EmeraldGreen else SlateText,
                            fontWeight = if (isSpeaking) FontWeight.Bold else FontWeight.Normal,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ChallengeMessageBubbleCard(
    message: ChallengeMessage,
    isMine: Boolean,
    isHostViewer: Boolean,
    isPlayingVoice: Boolean,
    voiceProgress: Float,
    onPlayToggleVoice: () -> Unit,
    onReact: (String) -> Unit,
    onReply: () -> Unit,
    onDelete: () -> Unit,
    onReport: () -> Unit,
    onImagePreview: (imageBase64: String, title: String) -> Unit,
    onAuthorClick: (String) -> Unit
) {
    var showReactionPicker by remember { mutableStateOf(false) }
    val imageBitmap = rememberAsyncBase64Bitmap(message.imageBase64)
    val groupedReactions = remember(message.reactions) {
        message.reactions.values.groupingBy { it }.eachCount().entries.toList()
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Bottom
    ) {
        if (!isMine) {
            UserAvatar(
                fullName = message.authorName,
                isTeacher = message.authorVerifiedTeacher,
                size = 32.dp,
                onClick = { onAuthorClick(message.authorId) }
            )
            Spacer(modifier = Modifier.width(6.dp))
        }

        Column(
            horizontalAlignment = if (isMine) Alignment.End else Alignment.Start,
            modifier = Modifier.widthIn(max = 310.dp)
        ) {
            Surface(
                color = if (isMine) RoyalBlue else CardWhite,
                shape = RoundedCornerShape(
                    topStart = 16.dp,
                    topEnd = 16.dp,
                    bottomStart = if (isMine) 16.dp else 4.dp,
                    bottomEnd = if (isMine) 4.dp else 16.dp
                ),
                shadowElevation = 1.dp,
                modifier = Modifier
                    .border(
                        width = if (isMine) 0.dp else 1.dp,
                        color = if (isMine) Color.Transparent else DividerGray,
                        shape = RoundedCornerShape(
                            topStart = 16.dp,
                            topEnd = 16.dp,
                            bottomStart = if (isMine) 16.dp else 4.dp,
                            bottomEnd = if (isMine) 4.dp else 16.dp
                        )
                    )
                    .combinedClickable(
                        onClick = { showReactionPicker = !showReactionPicker },
                        onLongClick = { showReactionPicker = true }
                    )
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Header
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (isMine) "أنت" else message.authorName,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (isMine) Color.White else RoyalBlue,
                            modifier = Modifier.clickable { onAuthorClick(message.authorId) }
                        )
                        if (message.authorVerifiedTeacher) {
                            Icon(
                                imageVector = Icons.Filled.Verified,
                                contentDescription = "أستاذ موثق",
                                tint = if (isMine) Color.White else VerifiedGold,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        Text(
                            text = formatTimestampAr(message.createdAt),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isMine) Color.White.copy(alpha = 0.78f) else MutedSlate
                        )
                    }

                    // Reply preview
                    if (message.replyToPreview.isNotBlank()) {
                        Surface(
                            color = if (isMine) Color.White.copy(alpha = 0.16f) else InputBackground,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
                                Text(
                                    text = message.replyToAuthorName.ifBlank { "رد" },
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (isMine) Color.White else RoyalBlue
                                )
                                Text(
                                    text = message.replyToPreview,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isMine) Color.White.copy(alpha = 0.85f) else MutedSlate,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    // Voice Note Interactive Card
                    if (message.hasVoiceNote()) {
                        Surface(
                            color = if (isMine) Color.White.copy(alpha = 0.18f) else EmeraldGreenContainer.copy(alpha = 0.7f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onPlayToggleVoice)
                                .testTag("voice_bubble_${message.id}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    color = if (isMine) Color.White else EmeraldGreen,
                                    shape = CircleShape,
                                    modifier = Modifier.size(38.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (isPlayingVoice) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                            contentDescription = if (isPlayingVoice) "إيقاف الصوت" else "تشغيل الصوت",
                                            tint = if (isMine) RoyalBlue else Color.White,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    LinearProgressIndicator(
                                        progress = { if (isPlayingVoice) voiceProgress.coerceIn(0.05f, 1f) else 0f },
                                        color = if (isMine) Color.White else EmeraldGreen,
                                        trackColor = if (isMine) Color.White.copy(alpha = 0.3f) else DividerGray,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(4.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = if (isPlayingVoice) "جاري التشغيل..." else "مشاركة صوتية",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = if (isMine) Color.White else SlateText
                                        )
                                        val mins = message.audioDurationSec / 60L
                                        val secs = message.audioDurationSec % 60L
                                        Text(
                                            text = "$mins:${secs.toString().padStart(2, '0')}",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = if (isMine) Color.White else EmeraldGreen
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Attached Image
                    if (imageBitmap != null) {
                        Image(
                            bitmap = imageBitmap,
                            contentDescription = "صورة مرفقة من ${message.authorName}",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    onImagePreview(message.imageBase64, "مشاركة ${message.authorName}")
                                }
                        )
                    }

                    // Text content
                    if (message.content.isNotBlank()) {
                        Text(
                            text = message.content,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (isMine) Color.White else SlateText
                        )
                    }
                }
            }

            // Reactions + quick action strip
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.padding(top = 2.dp, start = 4.dp, end = 4.dp)
            ) {
                groupedReactions.forEach { (emoji, count) ->
                    Surface(
                        color = RoyalBlueContainer,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.clickable { onReact(emoji) }
                    ) {
                        Text(
                            text = if (count > 1) "$emoji $count" else emoji,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                IconButton(onClick = onReply, modifier = Modifier.size(30.dp)) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Reply,
                        contentDescription = "رد",
                        tint = MutedSlate,
                        modifier = Modifier.size(16.dp)
                    )
                }

                if (!isMine) {
                    IconButton(onClick = onReport, modifier = Modifier.size(30.dp)) {
                        Icon(
                            imageVector = Icons.Outlined.Flag,
                            contentDescription = "إبلاغ",
                            tint = MutedSlate,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }

                if (isMine || isHostViewer) {
                    IconButton(onClick = onDelete, modifier = Modifier.size(30.dp)) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = "حذف",
                            tint = DangerRed.copy(alpha = 0.8f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            if (showReactionPicker) {
                Surface(
                    color = CardWhite,
                    shape = RoundedCornerShape(20.dp),
                    shadowElevation = 3.dp,
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ChallengeQuickEmojis.forEach { emoji ->
                            Text(
                                text = emoji,
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier
                                    .clickable {
                                        onReact(emoji)
                                        showReactionPicker = false
                                    }
                                    .padding(horizontal = 3.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
