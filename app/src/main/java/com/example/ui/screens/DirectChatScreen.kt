package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.DirectConversation
import com.example.model.DirectMessage
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.ui.components.FullscreenImageViewerDialog
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DangerRedContainer
import com.example.ui.theme.DividerGray
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueContainer
import com.example.ui.theme.SlateText
import com.example.ui.theme.StudioBg
import com.example.ui.theme.UserAvatar
import com.example.ui.theme.WarningAmberContainer
import com.example.ui.theme.formatChatTimeAr
import com.example.util.VoicePlayerController
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DirectChatScreen(
    currentUser: UserProfile,
    conversationState: UiState<DirectConversation?>,
    messagesState: UiState<List<DirectMessage>>,
    onBack: () -> Unit,
    onPeerProfileClick: (String) -> Unit,
    onSendMessage: (peerUid: String, content: String, imageBase64: String, reply: PendingChatReply?, onSent: () -> Unit) -> Unit,
    onReactMessage: (DirectMessage, String) -> Unit,
    onDeleteMessage: (String) -> Unit,
    onReportMessage: (DirectMessage) -> Unit,
    canSendMessage: Boolean = true,
    disabledReasonMessage: String = "",
    isBlockedByMe: Boolean = false,
    showFollowBackButton: Boolean = false,
    onFollowBackClick: () -> Unit = {},
    onToggleBlockUser: () -> Unit = {},
    onReportUser: () -> Unit = {},
    onReportImage: (DirectMessage) -> Unit = {},
    onOpenAppealClick: (() -> Unit)? = null,
    hasMoreOlder: Boolean = false,
    isLoadingOlder: Boolean = false,
    onLoadOlder: () -> Unit = {},
    fallbackPeerUid: String = "",
    peerProfile: UserProfile? = null,
    onSendVoice: ((peerUid: String, audioBase64: String, durationSec: Long, reply: PendingChatReply?, onSent: () -> Unit) -> Unit)? = null
) {
    val context = LocalContext.current
    var messageText by remember { mutableStateOf("") }
    var attachedImageBase64 by remember { mutableStateOf("") }
    var replyTarget by remember { mutableStateOf<PendingChatReply?>(null) }
    var previewImageMsg by remember { mutableStateOf<DirectMessage?>(null) }
    val listState = rememberLazyListState()

    val voicePlayer = remember(context) { VoicePlayerController(context.applicationContext) }
    var playingMsgId by remember { mutableStateOf<String?>(null) }
    var playProgress by remember { mutableFloatStateOf(0f) }

    DisposableEffect(voicePlayer) {
        onDispose { voicePlayer.stop() }
    }
    LaunchedEffect(playingMsgId) {
        if (playingMsgId == null) {
            playProgress = 0f
            return@LaunchedEffect
        }
        while (playingMsgId != null) {
            playProgress = voicePlayer.currentPositionFraction()
            delay(120L)
        }
    }

    val conv = (conversationState as? UiState.Success)?.data
    val peerUid = conv?.participantIds?.firstOrNull { it != currentUser.uid }
        ?.takeIf { it.isNotBlank() } ?: fallbackPeerUid
    val peerName = conv?.participantNames?.get(peerUid).orEmpty().ifBlank { "محادثة خاصة" }
    val peerVerified = conv?.participantVerified?.get(peerUid) == true

    val loadedMessages = (messagesState as? UiState.Success)?.data.orEmpty()
    val showLoadOlderHeader = hasMoreOlder && loadedMessages.size >= 20
    val latestMsgId = loadedMessages.lastOrNull()?.id
    LaunchedEffect(latestMsgId) {
        if (loadedMessages.isNotEmpty() && latestMsgId != null) {
            listState.animateScrollToItem(loadedMessages.lastIndex + if (showLoadOlderHeader) 1 else 0)
        }
    }
    LaunchedEffect(listState, showLoadOlderHeader, isLoadingOlder) {
        if (!showLoadOlderHeader || isLoadingOlder) return@LaunchedEffect
        snapshotFlow { listState.isScrollInProgress && listState.firstVisibleItemIndex == 0 }
            .distinctUntilChanged()
            .collect { atTopWhileScrolling ->
                if (atTopWhileScrolling && !isLoadingOlder) {
                    onLoadOlder()
                }
            }
    }

    Scaffold(
        containerColor = StudioBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        val peerOnline = peerProfile?.isCurrentlyOnline() == true
                        val statusLabel = when {
                            peerOnline && peerVerified -> "أستاذ موثق • متصل الآن"
                            peerOnline -> "متصل الآن"
                            peerVerified -> "أستاذ موثق"
                            else -> "محادثة خاصة"
                        }
                        MessengerTopBarHeader(
                            title = peerProfile?.fullName?.takeIf { it.isNotBlank() } ?: peerName,
                            subtitle = statusLabel,
                            avatarName = peerName,
                            avatarBase64 = peerProfile?.avatarBase64.orEmpty(),
                            isOnline = peerOnline,
                            isVerifiedTeacher = peerVerified,
                            onClick = if (peerUid.isNotBlank()) {
                                { onPeerProfileClick(peerUid) }
                            } else null
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "رجوع",
                                tint = SlateText
                            )
                        }
                    },
                    actions = {
                        if (peerUid.isNotBlank()) {
                            IconButton(
                                onClick = onToggleBlockUser,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("dm_block_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Block,
                                    contentDescription = if (isBlockedByMe) "إلغاء الحظر" else "حظر المستخدم",
                                    tint = if (isBlockedByMe) EmeraldGreen else DangerRed
                                )
                            }
                            IconButton(
                                onClick = onReportUser,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("dm_report_user_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Flag,
                                    contentDescription = "إبلاغ عن المستخدم",
                                    tint = MutedSlate
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = CardWhite)
                )
                HorizontalDivider(color = DividerGray)
            }
        },
        bottomBar = {
            if (canSendMessage) {
                MessengerChatComposer(
                    value = messageText,
                    onValueChange = { if (it.length <= 2000) messageText = it },
                    placeholder = "رسالة...",
                    inputTag = "direct_chat_input",
                    sendButtonTag = "send_direct_chat_button",
                    selectedImageBase64 = attachedImageBase64,
                    onImageSelected = { attachedImageBase64 = it },
                    replyTarget = replyTarget,
                    onClearReply = { replyTarget = null },
                    onSend = {
                        val txt = messageText
                        val img = attachedImageBase64
                        val rep = replyTarget
                        if (txt.isNotBlank() || img.isNotBlank()) {
                            onSendMessage(peerUid, txt, img, rep) {
                                messageText = ""
                                attachedImageBase64 = ""
                                replyTarget = null
                            }
                        }
                    },
                    onQuickLike = {
                        onSendMessage(peerUid, "❤️", "", null) {}
                    },
                    onSendVoice = if (onSendVoice != null) {
                        { audioB64, durSec ->
                            val rep = replyTarget
                            onSendVoice(peerUid, audioB64, durSec, rep) {
                                replyTarget = null
                            }
                        }
                    } else null
                )
            } else {
                Surface(
                    color = WarningAmberContainer,
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .testTag("dm_locked_banner")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = null,
                                tint = DangerRed,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = disabledReasonMessage.ifBlank {
                                    "لا يمكنك إرسال رسالة لهذا المستخدم حتى يقوم بمتابعتك أيضاً."
                                },
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = SlateText,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (showFollowBackButton) {
                                Button(
                                    onClick = onFollowBackClick,
                                    colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.testTag("dm_follow_back_button")
                                ) {
                                    Text("متابعة")
                                }
                            }
                            if (isBlockedByMe) {
                                OutlinedButton(
                                    onClick = onToggleBlockUser,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.testTag("dm_unblock_banner_button")
                                ) {
                                    Text("إلغاء الحظر", color = DangerRed)
                                }
                            }
                            if (onOpenAppealClick != null) {
                                OutlinedButton(
                                    onClick = onOpenAppealClick,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.testTag("dm_appeal_button")
                                ) {
                                    Text("تقديم اعتراض", color = RoyalBlue)
                                }
                            }
                        }
                    }
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (messagesState) {
                is UiState.Loading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = RoyalBlue
                    )
                }

                is UiState.Error -> {
                    Text(
                        text = messagesState.message,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(16.dp)
                    )
                }

                is UiState.Success -> {
                    if (messagesState.data.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            UserAvatar(
                                fullName = peerName,
                                isTeacher = peerVerified,
                                size = 76.dp,
                                avatarBase64 = peerProfile?.avatarBase64.orEmpty(),
                                online = peerProfile?.isCurrentlyOnline() == true
                            )
                            Text(
                                text = peerName,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = SlateText
                            )
                            Text(
                                text = if (peerVerified) "أستاذ موثق على MIMO DZ" else "عضو في مجتمع MIMO DZ",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedSlate
                            )
                            if (peerUid.isNotBlank()) {
                                Button(onClick = { onPeerProfileClick(peerUid) }) {
                                    Text("عرض الملف الشخصي")
                                }
                            }
                        }
                    } else {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (showLoadOlderHeader) {
                                item(key = "load_older_header", contentType = "load_older") {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 6.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isLoadingOlder) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(22.dp),
                                                strokeWidth = 2.dp,
                                                color = RoyalBlue
                                            )
                                        } else {
                                            Surface(
                                                onClick = onLoadOlder,
                                                color = RoyalBlueContainer,
                                                shape = RoundedCornerShape(18.dp),
                                                modifier = Modifier.testTag("load_older_messages_button")
                                            ) {
                                                Text(
                                                    text = "↑ تحميل رسائل أقدم",
                                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                    color = RoyalBlue,
                                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            itemsIndexed(
                                items = messagesState.data,
                                key = { _, item -> item.id },
                                contentType = { _, _ -> "chat_message" }
                            ) { idx, msg ->
                                val isMine = msg.senderId == currentUser.uid
                                val nextMsg = messagesState.data.getOrNull(idx + 1)
                                val isLastInGroup = nextMsg == null || nextMsg.senderId != msg.senderId

                                InstagramChatBubble(
                                    authorName = msg.senderName,
                                    isVerifiedTeacher = msg.senderVerifiedTeacher,
                                    wilayaOrRole = "",
                                    content = msg.content,
                                    imageBase64 = msg.imageBase64,
                                    replyToAuthorName = msg.replyToAuthorName,
                                    replyToPreview = msg.replyToPreview,
                                    reactions = msg.reactions,
                                    timestampLabel = formatChatTimeAr(msg.createdAt),
                                    isMine = isMine,
                                    showAvatarAndHeader = isLastInGroup,
                                    authorAvatarBase64 = if (isMine) currentUser.avatarBase64 else peerProfile?.avatarBase64.orEmpty(),
                                    isAuthorOnline = !isMine && peerProfile?.isCurrentlyOnline() == true,
                                    reportButtonTag = "report_dm_msg_${msg.id}",
                                    onAuthorClick = if (!isMine && peerUid.isNotBlank()) {
                                        { onPeerProfileClick(peerUid) }
                                    } else null,
                                    onImagePreview = { _, _ -> previewImageMsg = msg },
                                    onReact = { emoji -> onReactMessage(msg, emoji) },
                                    onReplyClick = {
                                        replyTarget = PendingChatReply(
                                            messageId = msg.id,
                                            authorName = msg.senderName,
                                            preview = msg.content.ifBlank {
                                                if (msg.hasVoiceNote()) "🎤 رسالة صوتية" else "📷 صورة"
                                            }
                                        )
                                    },
                                    onDeleteClick = if (isMine) {
                                        { onDeleteMessage(msg.id) }
                                    } else null,
                                    onReportImage = if (msg.imageBase64.isNotBlank()) {
                                        { onReportImage(msg) }
                                    } else null,
                                    onReportClick = { onReportMessage(msg) },
                                    audioBase64 = msg.audioBase64,
                                    audioDurationSec = msg.audioDurationSec,
                                    isPlayingVoice = playingMsgId == msg.id,
                                    voiceProgress = if (playingMsgId == msg.id) playProgress else 0f,
                                    onPlayToggleVoice = if (msg.audioBase64.isNotBlank()) {
                                        {
                                            if (playingMsgId == msg.id) {
                                                voicePlayer.stop()
                                                playingMsgId = null
                                            } else {
                                                playingMsgId = msg.id
                                                voicePlayer.playBase64(
                                                    messageId = msg.id,
                                                    audioBase64 = msg.audioBase64,
                                                    onCompleted = {
                                                        if (playingMsgId == msg.id) playingMsgId = null
                                                    },
                                                    onError = { err ->
                                                        if (playingMsgId == msg.id) playingMsgId = null
                                                        Toast.makeText(context, err, Toast.LENGTH_SHORT).show()
                                                    }
                                                )
                                            }
                                        }
                                    } else null
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    previewImageMsg?.let { msg ->
        if (msg.imageBase64.isNotBlank()) {
            FullscreenImageViewerDialog(
                imageBase64 = msg.imageBase64,
                title = msg.senderName,
                onReportImage = {
                    previewImageMsg = null
                    onReportImage(msg)
                },
                onDismiss = { previewImageMsg = null }
            )
        }
    }
}
