package com.example.ui.screens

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
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.model.PrivateRoom
import com.example.model.RoomMessage
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.ui.components.FullscreenImageViewerDialog
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DividerGray
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueContainer
import com.example.ui.theme.SlateText
import com.example.ui.theme.StudioBg
import com.example.ui.theme.VerifiedGold
import com.example.ui.theme.VerifiedGoldContainer
import com.example.ui.theme.WarningAmberContainer
import com.example.ui.theme.formatChatTimeAr
import com.example.util.VoicePlayerController
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoomDetailScreen(
    currentUser: UserProfile,
    roomState: UiState<PrivateRoom?>,
    messagesState: UiState<List<RoomMessage>>,
    onBack: () -> Unit,
    onAddStudentById: (PrivateRoom, String, () -> Unit) -> Unit,
    onLeaveRoom: (PrivateRoom) -> Unit,
    onSendMessage: (PrivateRoom, content: String, imageBase64: String, reply: PendingChatReply?, onSent: () -> Unit) -> Unit,
    onReactMessage: (String, RoomMessage, String) -> Unit,
    onDeleteMessage: (String, String) -> Unit,
    onAuthorClick: (String) -> Unit,
    onReportMessage: (RoomMessage) -> Unit,
    isRestricted: Boolean = false,
    restrictionBannerText: String = "",
    onOpenAppealClick: (() -> Unit)? = null,
    onReportImage: (RoomMessage) -> Unit = {},
    hasMoreOlder: Boolean = false,
    isLoadingOlder: Boolean = false,
    onLoadOlder: () -> Unit = {},
    onJoinPublicRoom: (PrivateRoom) -> Unit = {},
    onToggleRoomVisibility: (PrivateRoom, Boolean) -> Unit = { _, _ -> },
    onToggleBroadcastMode: (PrivateRoom, Boolean) -> Unit = { _, _ -> },
    onSendVoice: ((PrivateRoom, audioBase64: String, durationSec: Long, reply: PendingChatReply?, onSent: () -> Unit) -> Unit)? = null,
    isAdmin: Boolean = false
) {
    val context = LocalContext.current
    var messageInput by remember { mutableStateOf("") }
    var attachedImageBase64 by remember { mutableStateOf("") }
    var replyTarget by remember { mutableStateOf<PendingChatReply?>(null) }
    var previewImageMsg by remember { mutableStateOf<RoomMessage?>(null) }
    var showAddStudentDialog by remember { mutableStateOf(false) }
    var showLeaveRoomDialog by remember { mutableStateOf(false) }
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

    val room = (roomState as? UiState.Success)?.data
    val isMember = room != null && currentUser.uid in room.memberIds
    val hasRoomAccess = isMember || isAdmin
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
                        MessengerTopBarHeader(
                            title = room?.title ?: "مجموعة الأستاذ",
                            subtitle = if (room != null) {
                                val kind = if (room.publicRoom) "عامة" else "خاصة"
                                val mode = if (room.broadcastOnly) "قناة بث" else "دردشة"
                                "${room.subject} • $mode ($kind) • ${room.memberIds.size} أعضاء"
                            } else "مجموعة الأستاذ",
                            icon = when {
                                room?.broadcastOnly == true -> Icons.Filled.Campaign
                                room?.publicRoom == true -> Icons.Filled.Public
                                else -> Icons.Filled.Groups
                            }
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
                        if (room != null && room.teacherId == currentUser.uid) {
                            OutlinedButton(
                                onClick = { showAddStudentDialog = true },
                                modifier = Modifier
                                    .padding(end = 8.dp)
                                    .testTag("add_student_by_id_button"),
                                shape = RoundedCornerShape(20.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PersonAdd,
                                    contentDescription = null,
                                    tint = EmeraldGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "+ تلميذ",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = EmeraldGreen
                                )
                            }
                        } else if (room != null && isMember) {
                            IconButton(
                                onClick = { showLeaveRoomDialog = true },
                                modifier = Modifier.testTag("leave_room_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                                    contentDescription = "مغادرة المجموعة",
                                    tint = DangerRed
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = CardWhite)
                )
                if (room != null && room.teacherId == currentUser.uid) {
                    HorizontalDivider(color = DividerGray)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { onToggleRoomVisibility(room, !room.publicRoom) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("toggle_room_visibility_button"),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = if (room.publicRoom) Icons.Filled.Public else Icons.Filled.Lock,
                                contentDescription = null,
                                tint = if (room.publicRoom) RoyalBlue else EmeraldGreen,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (room.publicRoom) "عامة (بالبحث)" else "خاصة (بالدعوة)",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (room.publicRoom) RoyalBlue else EmeraldGreen,
                                maxLines = 1
                            )
                        }
                        OutlinedButton(
                            onClick = { onToggleBroadcastMode(room, !room.broadcastOnly) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("toggle_room_broadcast_button"),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = if (room.broadcastOnly) Icons.Filled.Campaign else Icons.Filled.Forum,
                                contentDescription = null,
                                tint = if (room.broadcastOnly) VerifiedGold else EmeraldGreen,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (room.broadcastOnly) "قناة بث (المالك فقط)" else "دردشة مفتوحة",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (room.broadcastOnly) Color(0xFF92400E) else EmeraldGreen,
                                maxLines = 1
                            )
                        }
                    }
                }
                HorizontalDivider(color = DividerGray)
            }
        },
        bottomBar = {
            if (room != null && isMember && !isAdmin && room.broadcastOnly && room.teacherId != currentUser.uid) {
                Surface(
                    color = RoyalBlueContainer,
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .testTag("room_broadcast_readonly_banner")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Filled.Campaign, contentDescription = null, tint = RoyalBlue)
                        Text(
                            text = "قناة بث تعليمية — النشر مقتصر على الأستاذ المنشئ فقط",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = SlateText,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            } else if (room != null && hasRoomAccess && !isRestricted) {
                MessengerChatComposer(
                    value = messageInput,
                    onValueChange = { if (it.length <= 3000) messageInput = it },
                    placeholder = if (room.broadcastOnly) "انشر درساً أو إعلاناً في القناة..." else "اكتب درساً، ملخصاً، أو رسالة...",
                    inputTag = "room_message_input",
                    sendButtonTag = "send_room_message_button",
                    selectedImageBase64 = attachedImageBase64,
                    onImageSelected = { attachedImageBase64 = it },
                    replyTarget = replyTarget,
                    onClearReply = { replyTarget = null },
                    onSend = {
                        val txt = messageInput
                        val img = attachedImageBase64
                        val rep = replyTarget
                        if (txt.isNotBlank() || img.isNotBlank()) {
                            onSendMessage(room, txt, img, rep) {
                                messageInput = ""
                                attachedImageBase64 = ""
                                replyTarget = null
                            }
                        }
                    },
                    onQuickLike = {
                        onSendMessage(room, "❤️", "", null) {}
                    },
                    onSendVoice = if (onSendVoice != null) {
                        { audioB64, durSec ->
                            val rep = replyTarget
                            onSendVoice(room, audioB64, durSec, rep) {
                                replyTarget = null
                            }
                        }
                    } else null
                )
            } else if (isRestricted && isMember) {
                Surface(
                    color = WarningAmberContainer,
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .testTag("chat_restricted_banner")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Filled.Lock, contentDescription = null, tint = DangerRed)
                        Text(
                            text = restrictionBannerText.ifBlank { "تم تقييد إرسال الرسائل مؤقتاً." },
                            style = MaterialTheme.typography.bodyMedium,
                            color = SlateText,
                            modifier = Modifier.weight(1f)
                        )
                        if (onOpenAppealClick != null) {
                            OutlinedButton(onClick = onOpenAppealClick) {
                                Text("تقديم اعتراض", color = RoyalBlue)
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
            if (room != null && !hasRoomAccess) {
                Card(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .fillMaxWidth()
                        .padding(20.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardWhite),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = if (room.publicRoom) Icons.Filled.Public else Icons.Filled.Lock,
                            contentDescription = null,
                            tint = if (room.publicRoom) RoyalBlue else DangerRed,
                            modifier = Modifier.size(44.dp)
                        )
                        Text(
                            text = room.title,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = SlateText
                        )
                        Text(
                            text = "${room.subject} • الأستاذ ${room.teacherName} • ${room.memberIds.size} أعضاء",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedSlate
                        )
                        if (room.description.isNotBlank()) {
                            Text(
                                text = room.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = SlateText
                            )
                        }
                        if (room.publicRoom) {
                            Button(
                                onClick = { onJoinPublicRoom(room) },
                                colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("room_detail_join_button")
                            ) {
                                Text("انضمام إلى المجموعة وبدء المحادثة")
                            }
                        } else {
                            Text(
                                text = "هذه الغرفة خاصة ولا يمكن دخولها إلا بإضافة من الأستاذ.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = DangerRed
                            )
                        }
                    }
                }
            } else when (messagesState) {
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
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "ابدأ المحادثة التعليمية داخل الغرفة",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = SlateText
                            )
                            Text(
                                text = "يمكن للأستاذ مشاركة التوجيهات والدروس والصور هنا مباشرة",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedSlate
                            )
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
                                val isMine = msg.authorId == currentUser.uid
                                val nextMsg = messagesState.data.getOrNull(idx + 1)
                                val showAvatarAndHeader = nextMsg == null || nextMsg.authorId != msg.authorId

                                InstagramChatBubble(
                                    authorName = msg.authorName,
                                    isVerifiedTeacher = msg.authorVerifiedTeacher,
                                    wilayaOrRole = if (msg.authorVerifiedTeacher) "أستاذ" else "",
                                    content = msg.content,
                                    imageBase64 = msg.imageBase64,
                                    replyToAuthorName = msg.replyToAuthorName,
                                    replyToPreview = msg.replyToPreview,
                                    reactions = msg.reactions,
                                    timestampLabel = formatChatTimeAr(msg.createdAt),
                                    isMine = isMine,
                                    showAvatarAndHeader = showAvatarAndHeader,
                                    reportButtonTag = "report_room_msg_${msg.id}",
                                    onAuthorClick = if (!isMine) {
                                        { onAuthorClick(msg.authorId) }
                                    } else null,
                                    onImagePreview = { _, _ -> previewImageMsg = msg },
                                    onReact = { emoji -> onReactMessage(msg.roomId, msg, emoji) },
                                    onReplyClick = {
                                        replyTarget = PendingChatReply(
                                            messageId = msg.id,
                                            authorName = msg.authorName,
                                            preview = msg.content.ifBlank {
                                                if (msg.hasVoiceNote()) "🎤 رسالة صوتية" else "📷 صورة"
                                            }
                                        )
                                    },
                                    onDeleteClick = if (isMine || isAdmin || (room != null && room.teacherId == currentUser.uid)) {
                                        { onDeleteMessage(msg.roomId, msg.id) }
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
                title = msg.authorName,
                onReportImage = {
                    previewImageMsg = null
                    onReportImage(msg)
                },
                onDismiss = { previewImageMsg = null }
            )
        }
    }

    if (showAddStudentDialog && room != null) {
        var studentIdInput by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddStudentDialog = false },
            title = { Text("إضافة تلميذ عبر ID", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "أدخل معرف التلميذ الخاص (مثال: DZ-4829) لإضافته فوراً إلى الغرفة.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSlate
                    )
                    OutlinedTextField(
                        value = studentIdInput,
                        onValueChange = { if (it.length <= 16) studentIdInput = it },
                        label = { Text("معرف التلميذ (#DZ-XXXX)") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("student_short_id_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (studentIdInput.isNotBlank()) {
                            onAddStudentById(room, studentIdInput) {
                                showAddStudentDialog = false
                            }
                        }
                    },
                    enabled = studentIdInput.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                    modifier = Modifier.testTag("confirm_add_student_button")
                ) {
                    Text("إضافة")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddStudentDialog = false }) {
                    Text("إلغاء")
                }
            }
        )
    }

    if (showLeaveRoomDialog && room != null) {
        AlertDialog(
            onDismissRequest = { showLeaveRoomDialog = false },
            title = { Text("مغادرة المجموعة") },
            text = {
                Text(
                    if (room.publicRoom) {
                        "هل تريد مغادرة مجموعة «${room.title}»؟ يمكنك إعادة الانضمام إليها لاحقاً من البحث."
                    } else {
                        "هل تريد مغادرة غرفة «${room.title}»؟ يمكنك الانضمام مجدداً فقط إذا أعاد الأستاذ إضافتك."
                    },
                    color = MutedSlate
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLeaveRoomDialog = false
                        onLeaveRoom(room)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed, contentColor = Color.White),
                    modifier = Modifier.testTag("confirm_leave_room_button")
                ) {
                    Text("مغادرة")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLeaveRoomDialog = false }) {
                    Text("إلغاء")
                }
            }
        )
    }
}
