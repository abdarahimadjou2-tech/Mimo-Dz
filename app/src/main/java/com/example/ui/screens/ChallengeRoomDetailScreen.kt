package com.example.ui.screens

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.PanTool
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.model.ChallengeMessage
import com.example.model.ChallengeRoom
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.ui.components.ChallengeLiveStageStrip
import com.example.ui.components.ChallengeMessageBubbleCard
import com.example.ui.components.ChallengeTopicBoardCard
import com.example.ui.components.FullscreenImageViewerDialog
import com.example.ui.components.FullscreenInteractiveTopicModal
import com.example.ui.components.findActivity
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
import com.example.ui.theme.SurfaceBackground
import com.example.util.ImageCompressionPreset
import com.example.util.VoicePlayerController
import com.example.util.VoiceRecorderController
import com.example.util.compressImageWithStats
import com.example.util.rememberAsyncBase64Bitmap
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChallengeRoomDetailScreen(
    currentUser: UserProfile,
    roomState: UiState<ChallengeRoom?>,
    messagesState: UiState<List<ChallengeMessage>>,
    isRestricted: Boolean,
    restrictionBannerText: String,
    onBack: () -> Unit,
    onLeaveRoom: (ChallengeRoom) -> Unit,
    onRequestSpeak: (ChallengeRoom) -> Unit,
    onCancelSpeakRequest: (ChallengeRoom) -> Unit,
    onApproveSpeakRequest: (ChallengeRoom, String) -> Unit,
    onRejectSpeakRequest: (ChallengeRoom, String) -> Unit,
    onToggleGlobalMicLock: (ChallengeRoom, Boolean) -> Unit,
    onToggleSpeakerMicMute: (ChallengeRoom, String, Boolean) -> Unit,
    onDemoteSpeakerToViewer: (ChallengeRoom, String) -> Unit,
    onKickParticipant: (ChallengeRoom, String) -> Unit,
    onToggleRoomStatus: (ChallengeRoom, Boolean) -> Unit,
    onBroadcastPublicCall: (ChallengeRoom) -> Unit,
    onUpdateTopicImage: (ChallengeRoom, String) -> Unit,
    onDeleteRoom: (ChallengeRoom) -> Unit,
    onSpeakingStateChange: (roomId: String, speaking: Boolean, speakerName: String) -> Unit,
    onSendMessage: (
        room: ChallengeRoom,
        content: String,
        imageBase64: String,
        audioBase64: String,
        audioDurationSec: Long,
        replyTo: PendingChatReply?,
        onSent: () -> Unit
    ) -> Unit,
    onReactMessage: (roomId: String, ChallengeMessage, String) -> Unit,
    onDeleteMessage: (roomId: String, String) -> Unit,
    onReportRoom: (ChallengeRoom) -> Unit,
    onReportMessage: (ChallengeMessage) -> Unit,
    onAuthorClick: (String) -> Unit
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val scope = rememberCoroutineScope()

    val recorder = remember(context) { VoiceRecorderController(context.applicationContext) }
    val player = remember(context) { VoicePlayerController(context.applicationContext) }

    var isRecordingVoice by remember { mutableStateOf(false) }
    var recordingSeconds by remember { mutableLongStateOf(0L) }
    var micAmplitude by remember { mutableFloatStateOf(0.15f) }

    var playingMsgId by remember { mutableStateOf<String?>(null) }
    var voicePlayProgress by remember { mutableFloatStateOf(0f) }
    var autoplayVoice by remember { mutableStateOf(true) }
    var lastAutoplayedMsgId by remember { mutableStateOf<String?>(null) }

    var isLandscapeScreen by remember { mutableStateOf(false) }
    var showTopicFullscreen by remember { mutableStateOf(false) }
    var showHostControlsSheet by remember { mutableStateOf(false) }
    var previewImagePair by remember { mutableStateOf<Pair<String, String>?>(null) }

    var messageInput by remember { mutableStateOf("") }
    var pendingImageBase64 by remember { mutableStateOf("") }
    var pendingReply by remember { mutableStateOf<PendingChatReply?>(null) }
    var encodingReplyImage by remember { mutableStateOf(false) }

    val loadedRoom = (roomState as? UiState.Success)?.data
    val loadedMessages = (messagesState as? UiState.Success)?.data.orEmpty()

    DisposableEffect(Unit) {
        onDispose {
            recorder.stopAndDiscard()
            player.stop()
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    // Boot user gracefully if kicked by host
    LaunchedEffect(loadedRoom?.kickedIds, currentUser.uid) {
        if (loadedRoom != null && currentUser.uid in loadedRoom.kickedIds) {
            recorder.stopAndDiscard()
            player.stop()
            Toast.makeText(context, "تم طردك من هذه الغرفة من طرف صاحبها", Toast.LENGTH_LONG).show()
            onBack()
        }
    }

    fun startOrSendVoiceRecording(targetRoom: ChallengeRoom) {
        if (isRecordingVoice) {
            isRecordingVoice = false
            onSpeakingStateChange(targetRoom.id, false, "")
            scope.launch {
                val res = recorder.stopAndEncode()
                res.onSuccess { clip ->
                    onSendMessage(
                        targetRoom,
                        "",
                        "",
                        clip.audioBase64,
                        clip.durationSec,
                        pendingReply
                    ) {
                        pendingReply = null
                    }
                }.onFailure { err ->
                    Toast.makeText(
                        context,
                        err.localizedMessage ?: "تعذر حفظ المقطع الصوتي",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        } else {
            val started = recorder.startRecording()
            if (started.isSuccess) {
                recordingSeconds = 0L
                isRecordingVoice = true
                onSpeakingStateChange(targetRoom.id, true, currentUser.fullName)
            } else {
                Toast.makeText(context, "تعذر تشغيل المايكروفون", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            loadedRoom?.let { startOrSendVoiceRecording(it) }
        } else {
            Toast.makeText(context, "يرجى منح إذن المايكروفون للتحدث في التحدي", Toast.LENGTH_SHORT).show()
        }
    }

    fun handleMicTap(targetRoom: ChallengeRoom) {
        if (targetRoom.isStopped() || isRestricted) return
        if (currentUser.uid !in targetRoom.speakerIds) return
        if (targetRoom.micLockedAll || currentUser.uid in targetRoom.mutedSpeakerIds) {
            Toast.makeText(context, "المايك مقفول من طرف صاحب الغرفة", Toast.LENGTH_SHORT).show()
            return
        }
        val hasPerm = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (hasPerm) {
            startOrSendVoiceRecording(targetRoom)
        } else {
            audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    // Recording amplitude + auto-stop timer
    LaunchedEffect(isRecordingVoice, loadedRoom?.id) {
        if (isRecordingVoice && loadedRoom != null) {
            while (isRecordingVoice) {
                recordingSeconds = recorder.elapsedSeconds()
                micAmplitude = recorder.currentAmplitudeNormalized()
                if (recordingSeconds >= 34L) {
                    startOrSendVoiceRecording(loadedRoom)
                    break
                }
                delay(180L)
            }
        }
    }

    // Voice playback progress polling
    LaunchedEffect(playingMsgId) {
        if (playingMsgId != null) {
            while (playingMsgId != null) {
                voicePlayProgress = player.currentPositionFraction()
                delay(150L)
            }
        } else {
            voicePlayProgress = 0f
        }
    }

    // Auto-play newly arriving voice message from peers when autoplayVoice is active
    LaunchedEffect(loadedMessages.lastOrNull()?.id, autoplayVoice) {
        val newest = loadedMessages.lastOrNull() ?: return@LaunchedEffect
        if (autoplayVoice &&
            newest.hasVoiceNote() &&
            newest.authorId != currentUser.uid &&
            newest.id != lastAutoplayedMsgId &&
            !isRecordingVoice
        ) {
            lastAutoplayedMsgId = newest.id
            playingMsgId = newest.id
            player.playBase64(
                messageId = newest.id,
                audioBase64 = newest.audioBase64,
                onCompleted = { playingMsgId = null },
                onError = { playingMsgId = null }
            )
        }
    }

    val replyImagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            encodingReplyImage = true
            scope.launch {
                val res = compressImageWithStats(context, uri, ImageCompressionPreset.BALANCED)
                encodingReplyImage = false
                if (res != null) {
                    pendingImageBase64 = res.base64
                } else {
                    Toast.makeText(context, "تعذر تجهيز الصورة", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    BackHandler {
        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        onBack()
    }

    Scaffold(
        containerColor = SurfaceBackground,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = loadedRoom?.title ?: "غرفة التحدي",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = SlateText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (loadedRoom != null) {
                            Text(
                                text = "${loadedRoom.subject} • ${if (loadedRoom.isStopped()) "متوقفة" else "مباشر"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (loadedRoom.isStopped()) DangerRed else EmeraldGreen,
                                maxLines = 1
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                            onBack()
                        },
                        modifier = Modifier.testTag("challenge_room_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
                    }
                },
                actions = {
                    if (loadedRoom != null) {
                        Surface(
                            onClick = {
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                cm.setPrimaryClip(ClipData.newPlainText("Challenge Code", loadedRoom.inviteCode))
                                Toast.makeText(context, "تم نسخ الرمز: ${loadedRoom.inviteCode}", Toast.LENGTH_SHORT).show()
                            },
                            color = RoyalBlueContainer,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("challenge_copy_code_pill")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = loadedRoom.inviteCode,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = RoyalBlue
                                )
                                Icon(
                                    imageVector = Icons.Filled.ContentCopy,
                                    contentDescription = "نسخ رمز الدعوة",
                                    tint = RoyalBlue,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }

                        if (loadedRoom.hostId == currentUser.uid) {
                            IconButton(
                                onClick = { showHostControlsSheet = true },
                                modifier = Modifier.testTag("challenge_host_controls_button")
                            ) {
                                BadgedBox(
                                    badge = {
                                        if (loadedRoom.requestSpeakerIds.isNotEmpty()) {
                                            Badge(containerColor = DangerRed) {
                                                Text(
                                                    text = loadedRoom.requestSpeakerIds.size.toString(),
                                                    color = Color.White
                                                )
                                            }
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AdminPanelSettings,
                                        contentDescription = "إدارة الغرفة",
                                        tint = RoyalBlue
                                    )
                                }
                            }
                        } else {
                            IconButton(
                                onClick = { onReportRoom(loadedRoom) },
                                modifier = Modifier.testTag("report_challenge_room_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Flag,
                                    contentDescription = "إبلاغ عن الغرفة",
                                    tint = MutedSlate
                                )
                            }
                            IconButton(
                                onClick = { onLeaveRoom(loadedRoom) },
                                modifier = Modifier.testTag("leave_challenge_room_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                                    contentDescription = "مغادرة الغرفة",
                                    tint = DangerRed
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CardWhite)
            )
        }
    ) { innerPadding ->
        when (roomState) {
            is UiState.Loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = RoyalBlue)
                }
            }

            is UiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Card(colors = CardDefaults.cardColors(containerColor = CardWhite)) {
                        Text(roomState.message, color = DangerRed, modifier = Modifier.padding(16.dp))
                    }
                }
            }

            is UiState.Success -> {
                val room = roomState.data
                if (room == null) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Card(colors = CardDefaults.cardColors(containerColor = CardWhite)) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text("انتهت هذه الغرفة أو تم حذفها من طرف صاحبها", color = SlateText)
                                Button(onClick = onBack) { Text("العودة") }
                            }
                        }
                    }
                    return@Scaffold
                }

                val isHost = room.hostId == currentUser.uid
                val isSpeaker = currentUser.uid in room.speakerIds
                val isMutedSpeaker = room.micLockedAll || currentUser.uid in room.mutedSpeakerIds
                val canSpeakMic = isSpeaker && !room.isStopped() && !isMutedSpeaker && !isRestricted

                val listState = rememberLazyListState()
                LaunchedEffect(loadedMessages.size) {
                    if (loadedMessages.isNotEmpty()) {
                        listState.animateScrollToItem(loadedMessages.lastIndex)
                    }
                }

                val togglePlayMessage: (ChallengeMessage) -> Unit = { msg ->
                    if (playingMsgId == msg.id) {
                        player.stop()
                        playingMsgId = null
                    } else {
                        playingMsgId = msg.id
                        player.playBase64(
                            messageId = msg.id,
                            audioBase64 = msg.audioBase64,
                            onCompleted = { playingMsgId = null },
                            onError = { playingMsgId = null }
                        )
                    }
                }

                val toggleScreenRotation: () -> Unit = {
                    isLandscapeScreen = !isLandscapeScreen
                    activity?.requestedOrientation = if (isLandscapeScreen) {
                        ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                    } else {
                        ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                    }
                }

                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    val useSplitLandscapeLayout = maxWidth >= 600.dp

                    val topicAndStagePane: @Composable (Modifier) -> Unit = { paneMod ->
                        Column(
                            modifier = paneMod.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ChallengeTopicBoardCard(
                                imageBase64 = room.topicImageBase64,
                                title = room.title,
                                description = room.description,
                                isLandscapeScreen = isLandscapeScreen,
                                onToggleLandscapeScreen = toggleScreenRotation,
                                onExpandFullscreen = { showTopicFullscreen = true }
                            )

                            ChallengeLiveStageStrip(
                                room = room,
                                autoplayVoice = autoplayVoice,
                                onToggleAutoplayVoice = { autoplayVoice = !autoplayVoice },
                                onAuthorClick = onAuthorClick
                            )

                            if (isHost && room.requestSpeakerIds.isNotEmpty()) {
                                val nextReqUid = room.requestSpeakerIds.first()
                                val reqName = room.participantNames[nextReqUid].orEmpty().ifBlank { "مستخدم" }
                                Surface(
                                    color = RoyalBlueContainer,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "$reqName يطلب الصعود للمشاركة",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = RoyalBlue,
                                            modifier = Modifier.weight(1f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        IconButton(
                                            onClick = { onApproveSpeakRequest(room, nextReqUid) },
                                            modifier = Modifier.size(40.dp)
                                        ) {
                                            Icon(Icons.Filled.Check, contentDescription = "قبول", tint = EmeraldGreen)
                                        }
                                        IconButton(
                                            onClick = { onRejectSpeakRequest(room, nextReqUid) },
                                            modifier = Modifier.size(40.dp)
                                        ) {
                                            Icon(Icons.Filled.Close, contentDescription = "رفض", tint = DangerRed)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    val chatAndComposerPane: @Composable (Modifier) -> Unit = { paneMod ->
                        Column(modifier = paneMod) {
                            LazyColumn(
                                state = listState,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(loadedMessages, key = { it.id }) { msg ->
                                    ChallengeMessageBubbleCard(
                                        message = msg,
                                        isMine = msg.authorId == currentUser.uid,
                                        isHostViewer = isHost,
                                        isPlayingVoice = playingMsgId == msg.id,
                                        voiceProgress = if (playingMsgId == msg.id) voicePlayProgress else 0f,
                                        onPlayToggleVoice = { togglePlayMessage(msg) },
                                        onReact = { emoji -> onReactMessage(room.id, msg, emoji) },
                                        onReply = {
                                            pendingReply = PendingChatReply(
                                                messageId = msg.id,
                                                authorName = msg.authorName,
                                                preview = msg.content.ifBlank { if (msg.hasVoiceNote()) "مشاركة صوتية" else "صورة" }
                                            )
                                        },
                                        onDelete = { onDeleteMessage(room.id, msg.id) },
                                        onReport = { onReportMessage(msg) },
                                        onImagePreview = { b64, title -> previewImagePair = b64 to title },
                                        onAuthorClick = onAuthorClick
                                    )
                                }
                            }

                            // Bottom Interaction Area
                            ChallengeBottomComposer(
                                room = room,
                                currentUser = currentUser,
                                isHost = isHost,
                                isSpeaker = isSpeaker,
                                isMutedSpeaker = isMutedSpeaker,
                                isRestricted = isRestricted,
                                restrictionBannerText = restrictionBannerText,
                                isRecordingVoice = isRecordingVoice,
                                recordingSeconds = recordingSeconds,
                                micAmplitude = micAmplitude,
                                messageInput = messageInput,
                                onMessageInputChange = { if (it.length <= 2400) messageInput = it },
                                pendingImageBase64 = pendingImageBase64,
                                encodingReplyImage = encodingReplyImage,
                                pendingReply = pendingReply,
                                onClearReply = { pendingReply = null },
                                onClearImage = { pendingImageBase64 = "" },
                                onPickImage = {
                                    if (!encodingReplyImage) {
                                        replyImagePicker.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    }
                                },
                                onSendTextOrImage = {
                                    onSendMessage(
                                        room,
                                        messageInput,
                                        pendingImageBase64,
                                        "",
                                        0L,
                                        pendingReply
                                    ) {
                                        messageInput = ""
                                        pendingImageBase64 = ""
                                        pendingReply = null
                                    }
                                },
                                onMicTap = { handleMicTap(room) },
                                onCancelVoiceRecord = {
                                    isRecordingVoice = false
                                    recorder.stopAndDiscard()
                                    onSpeakingStateChange(room.id, false, "")
                                },
                                onRequestSpeak = { onRequestSpeak(room) },
                                onCancelSpeakRequest = { onCancelSpeakRequest(room) },
                                onResumeRoom = { onToggleRoomStatus(room, true) }
                            )
                        }
                    }

                    if (useSplitLandscapeLayout) {
                        Row(modifier = Modifier.fillMaxSize()) {
                            topicAndStagePane(
                                Modifier
                                    .weight(0.95f)
                                    .fillMaxHeight()
                            )
                            chatAndComposerPane(
                                Modifier
                                    .weight(1.15f)
                                    .fillMaxHeight()
                            )
                        }
                    } else {
                        Column(modifier = Modifier.fillMaxSize()) {
                            topicAndStagePane(Modifier.fillMaxWidth())
                            chatAndComposerPane(
                                Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                            )
                        }
                    }
                }

                if (showTopicFullscreen && room.topicImageBase64.isNotBlank()) {
                    val latestMsg = loadedMessages.lastOrNull()
                    FullscreenInteractiveTopicModal(
                        imageBase64 = room.topicImageBase64,
                        title = room.title,
                        activeSpeakerName = room.activeSpeakerName,
                        latestCommentPreview = latestMsg?.let {
                            val txt = it.content.ifBlank { if (it.hasVoiceNote()) "مشاركة صوتية" else "صورة مرفقة" }
                            "${it.authorName}: $txt"
                        }.orEmpty(),
                        canUseMic = canSpeakMic,
                        isRecordingVoice = isRecordingVoice,
                        recordingSeconds = recordingSeconds,
                        onToggleRecordingVoice = { handleMicTap(room) },
                        onDismiss = { showTopicFullscreen = false }
                    )
                }

                if (showHostControlsSheet && isHost) {
                    ChallengeHostControlsSheet(
                        room = room,
                        onDismiss = { showHostControlsSheet = false },
                        onToggleGlobalMicLock = { lock -> onToggleGlobalMicLock(room, lock) },
                        onToggleRoomActive = { active -> onToggleRoomStatus(room, active) },
                        onBroadcastPublicCall = { onBroadcastPublicCall(room) },
                        onUpdateTopicImage = { img -> onUpdateTopicImage(room, img) },
                        onApproveSpeakRequest = { uid -> onApproveSpeakRequest(room, uid) },
                        onRejectSpeakRequest = { uid -> onRejectSpeakRequest(room, uid) },
                        onToggleSpeakerMicMute = { uid, mute -> onToggleSpeakerMicMute(room, uid, mute) },
                        onDemoteSpeakerToViewer = { uid -> onDemoteSpeakerToViewer(room, uid) },
                        onKickParticipant = { uid -> onKickParticipant(room, uid) },
                        onDeleteRoom = {
                            showHostControlsSheet = false
                            onDeleteRoom(room)
                        }
                    )
                }
            }
        }
    }

    previewImagePair?.let { (b64, title) ->
        FullscreenImageViewerDialog(
            imageBase64 = b64,
            title = title,
            onDismiss = { previewImagePair = null }
        )
    }
}

@Composable
private fun ChallengeBottomComposer(
    room: ChallengeRoom,
    currentUser: UserProfile,
    isHost: Boolean,
    isSpeaker: Boolean,
    isMutedSpeaker: Boolean,
    isRestricted: Boolean,
    restrictionBannerText: String,
    isRecordingVoice: Boolean,
    recordingSeconds: Long,
    micAmplitude: Float,
    messageInput: String,
    onMessageInputChange: (String) -> Unit,
    pendingImageBase64: String,
    encodingReplyImage: Boolean,
    pendingReply: PendingChatReply?,
    onClearReply: () -> Unit,
    onClearImage: () -> Unit,
    onPickImage: () -> Unit,
    onSendTextOrImage: () -> Unit,
    onMicTap: () -> Unit,
    onCancelVoiceRecord: () -> Unit,
    onRequestSpeak: () -> Unit,
    onCancelSpeakRequest: () -> Unit,
    onResumeRoom: () -> Unit
) {
    Surface(
        color = CardWhite,
        shadowElevation = 6.dp,
        modifier = Modifier
            .fillMaxWidth()
            .imePadding()
            .navigationBarsPadding()
    ) {
        when {
            room.isStopped() -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DangerRedContainer)
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "تم إيقاف الغرفة مؤقتاً من طرف صاحبها",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = DangerRed,
                        modifier = Modifier.weight(1f)
                    )
                    if (isHost) {
                        Button(
                            onClick = onResumeRoom,
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen)
                        ) {
                            Icon(Icons.Filled.PlayCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("تشغيل")
                        }
                    }
                }
            }

            isRestricted -> {
                Text(
                    text = restrictionBannerText.ifBlank { "تم تقييد الإرسال مؤقتاً" },
                    style = MaterialTheme.typography.bodySmall,
                    color = DangerRed,
                    modifier = Modifier.padding(14.dp)
                )
            }

            !isSpeaker -> {
                val hasRequested = currentUser.uid in room.requestSpeakerIds
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "وضع المشاهدة المباشرة",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = SlateText
                        )
                        Text(
                            text = if (hasRequested) "بانتظار موافقة صاحب الغرفة..." else "تتابع الحل الآن • اطلب الصعود للمشاركة بالمايك",
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedSlate
                        )
                    }
                    Button(
                        onClick = if (hasRequested) onCancelSpeakRequest else onRequestSpeak,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (hasRequested) MutedSlate else RoyalBlue
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("spectator_request_speak_button")
                    ) {
                        Icon(Icons.Filled.PanTool, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(if (hasRequested) "إلغاء الطلب" else "طلب الصعود")
                    }
                }
            }

            else -> {
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (pendingReply != null) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(RoyalBlueContainer.copy(alpha = 0.5f))
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "رد على ${pendingReply.authorName}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = RoyalBlue
                                )
                                Text(
                                    text = pendingReply.preview,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MutedSlate,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(onClick = onClearReply, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Filled.Close, contentDescription = "إلغاء الرد", modifier = Modifier.size(16.dp))
                            }
                        }
                    }

                    val pendingBitmap = rememberAsyncBase64Bitmap(pendingImageBase64)
                    if (pendingBitmap != null) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Image(
                                bitmap = pendingBitmap,
                                contentDescription = "صورة مرفقة",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            )
                            Text("صورة حل جاهزة للإرسال", style = MaterialTheme.typography.labelMedium, color = EmeraldGreen, modifier = Modifier.weight(1f))
                            IconButton(onClick = onClearImage, modifier = Modifier.size(36.dp)) {
                                Icon(Icons.Filled.Close, contentDescription = "إزالة", tint = DangerRed)
                            }
                        }
                    }

                    if (isRecordingVoice) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(EmeraldGreenContainer.copy(alpha = 0.65f))
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.GraphicEq,
                                contentDescription = null,
                                tint = EmeraldGreen,
                                modifier = Modifier.size((20f + micAmplitude * 10f).dp)
                            )
                            Text(
                                text = "جاري التسجيل... 0:${recordingSeconds.toString().padStart(2, '0')}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = SlateText,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedButton(onClick = onCancelVoiceRecord, shape = RoundedCornerShape(10.dp)) {
                                Text("إلغاء")
                            }
                            Button(
                                onClick = onMicTap,
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.testTag("challenge_send_voice_button")
                            ) {
                                Icon(Icons.Filled.Stop, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("إرسال")
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            IconButton(
                                onClick = onPickImage,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("challenge_attach_photo_button")
                            ) {
                                if (encodingReplyImage) {
                                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                } else {
                                    Icon(Icons.Filled.PhotoLibrary, contentDescription = "إرفاق صورة", tint = RoyalBlue)
                                }
                            }

                            Surface(
                                color = InputBackground,
                                shape = RoundedCornerShape(22.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                TextField(
                                    value = messageInput,
                                    onValueChange = onMessageInputChange,
                                    placeholder = { Text("اكتب كمنتاراً أو فكرة...", color = MutedSlate) },
                                    maxLines = 3,
                                    colors = TextFieldDefaults.colors(
                                        focusedContainerColor = Color.Transparent,
                                        unfocusedContainerColor = Color.Transparent,
                                        focusedIndicatorColor = Color.Transparent,
                                        unfocusedIndicatorColor = Color.Transparent
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("challenge_message_input")
                                )
                            }

                            if (messageInput.isNotBlank() || pendingImageBase64.isNotBlank()) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(Brush.linearGradient(listOf(RoyalBlue, EmeraldGreen)))
                                ) {
                                    IconButton(
                                        onClick = onSendTextOrImage,
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("challenge_send_text_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.Send,
                                            contentDescription = "إرسال التعليق",
                                            tint = Color.White
                                        )
                                    }
                                }
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(if (isMutedSpeaker) DangerRedContainer else EmeraldGreen)
                                ) {
                                    IconButton(
                                        onClick = onMicTap,
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("challenge_mic_button")
                                    ) {
                                        Icon(
                                            imageVector = if (isMutedSpeaker) Icons.Filled.MicOff else Icons.Filled.Mic,
                                            contentDescription = if (isMutedSpeaker) "المايك مقفول" else "تسجيل صوت بالمايك",
                                            tint = if (isMutedSpeaker) DangerRed else Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
