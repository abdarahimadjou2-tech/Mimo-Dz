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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.PanTool
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.TextButton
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
import com.example.ui.theme.VerifiedGold
import com.example.ui.theme.VerifiedGoldContainer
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
    onAuthorClick: (String) -> Unit,
    onLaunchQuizRound: (ChallengeRoom, String, List<String>, Int, Long) -> Unit = { _, _, _, _, _ -> },
    onSubmitQuizAnswer: (ChallengeRoom, Int) -> Unit = { _, _ -> },
    onAwardPoints: (ChallengeRoom, String, Long) -> Unit = { _, _, _ -> },
    isAdmin: Boolean = false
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
    var showHostExitConfirmDialog by remember { mutableStateOf(false) }
    var showInlineQuizDialog by remember { mutableStateOf(false) }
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

    val handleAttemptExit: () -> Unit = {
        val roomSnapshot = loadedRoom
        if (roomSnapshot != null && roomSnapshot.hostId == currentUser.uid) {
            showHostExitConfirmDialog = true
        } else {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            onBack()
        }
    }

    BackHandler {
        handleAttemptExit()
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
                        onClick = handleAttemptExit,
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

                            if (room.scoreboard.any { it.value > 0L }) {
                                val topScorers = room.sortedScoreboard().filter { it.second > 0L }.take(4)
                                LazyRow(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("room_live_scoreboard"),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    items(topScorers.size) { index ->
                                        val (uid, score) = topScorers[index]
                                        val medal = when (index) {
                                            0 -> "🥇"
                                            1 -> "🥈"
                                            2 -> "🥉"
                                            else -> "⭐"
                                        }
                                        val playerName = room.participantNames[uid].orEmpty().ifBlank {
                                            if (uid == room.hostId) room.hostName else "متنافس"
                                        }
                                        Surface(
                                            color = if (index == 0) VerifiedGoldContainer else CardWhite,
                                            border = BorderStroke(1.dp, if (index == 0) VerifiedGold else DividerGray),
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Text(medal, style = MaterialTheme.typography.labelMedium)
                                                Text(
                                                    text = playerName,
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = SlateText,
                                                    maxLines = 1
                                                )
                                                Text(
                                                    text = "+$score",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                                    color = RoyalBlue
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            if (room.hasActiveQuiz()) {
                                ChallengeLiveQuizCard(
                                    room = room,
                                    currentUid = currentUser.uid,
                                    isHost = isHost,
                                    onSelectOption = { idx -> onSubmitQuizAnswer(room, idx) },
                                    onLaunchNextRound = { showInlineQuizDialog = true }
                                )
                            } else if (isHost && !room.isStopped()) {
                                OutlinedButton(
                                    onClick = { showInlineQuizDialog = true },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 44.dp)
                                        .testTag("inline_start_quiz_button")
                                ) {
                                    Icon(Icons.Filled.Quiz, contentDescription = null, tint = RoyalBlue, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("إطلاق سؤال مسابقة موقوت (+${room.rewardPoints} XP)")
                                }
                            }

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
                                        isHostViewer = isHost || isAdmin,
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
                        },
                        onLaunchQuizRound = { q, opts, correctIdx, dur ->
                            onLaunchQuizRound(room, q, opts, correctIdx, dur)
                        },
                        onAwardPoints = { uid, delta ->
                            onAwardPoints(room, uid, delta)
                        }
                    )
                }

                if (showInlineQuizDialog && isHost) {
                    LaunchChallengeQuizDialog(
                        onDismiss = { showInlineQuizDialog = false },
                        onLaunch = { q, opts, correctIdx, dur ->
                            onLaunchQuizRound(room, q, opts, correctIdx, dur)
                            showInlineQuizDialog = false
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

    if (showHostExitConfirmDialog && loadedRoom != null && loadedRoom.hostId == currentUser.uid) {
        AlertDialog(
            onDismissRequest = { showHostExitConfirmDialog = false },
            title = { Text("مغادرة وحذف غرفة التحدي") },
            text = {
                Text(
                    "أنت مضيف هذه الغرفة؛ عند خروجك سيتم حذف الغرفة نهائياً وإغلاقها أمام جميع المشاركين. هل تريد الخروج وحذف الغرفة الآن؟",
                    color = MutedSlate
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showHostExitConfirmDialog = false
                        recorder.stopAndDiscard()
                        player.stop()
                        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                        onDeleteRoom(loadedRoom)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed, contentColor = Color.White),
                    modifier = Modifier.testTag("confirm_host_exit_delete_room_button")
                ) {
                    Text("حذف والخروج")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showHostExitConfirmDialog = false },
                    modifier = Modifier.testTag("cancel_host_exit_room_button")
                ) {
                    Text("البقاء في الغرفة")
                }
            }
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

@Composable
private fun ChallengeLiveQuizCard(
    room: ChallengeRoom,
    currentUid: String,
    isHost: Boolean,
    onSelectOption: (Int) -> Unit,
    onLaunchNextRound: () -> Unit
) {
    var remainingSec by remember(room.roundEndsAtMs, room.roundNumber) {
        mutableLongStateOf(
            if (room.roundEndsAtMs <= 0L) 0L
            else ((room.roundEndsAtMs - System.currentTimeMillis()) / 1000L).coerceAtLeast(0L)
        )
    }

    LaunchedEffect(room.roundEndsAtMs, room.roundNumber) {
        while (true) {
            val left = if (room.roundEndsAtMs <= 0L) 0L
            else ((room.roundEndsAtMs - System.currentTimeMillis()) / 1000L).coerceAtLeast(0L)
            remainingSec = left
            if (left <= 0L) break
            delay(1000L)
        }
    }

    val myAnswerIdx = room.quizAnswers[currentUid]?.toInt()
    val hasAnswered = myAnswerIdx != null
    val roundExpired = room.roundEndsAtMs > 0L && remainingSec <= 0L
    val revealAnswers = hasAnswered || roundExpired

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.5.dp, RoyalBlue.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
            .testTag("challenge_live_quiz_card"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Filled.Quiz, contentDescription = null, tint = RoyalBlue, modifier = Modifier.size(18.dp))
                    Text(
                        text = "الجولة #${room.roundNumber.coerceAtLeast(1L)} • +${room.rewardPoints} XP",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = RoyalBlue
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = if (roundExpired) DangerRedContainer else EmeraldGreenContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Timer,
                                contentDescription = null,
                                tint = if (roundExpired) DangerRed else EmeraldGreen,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = if (roundExpired) "انتهى الوقت" else "${remainingSec}ث",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (roundExpired) DangerRed else EmeraldGreen
                            )
                        }
                    }
                    if (isHost) {
                        Surface(
                            onClick = onLaunchNextRound,
                            color = RoyalBlueContainer,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("next_quiz_round_button")
                        ) {
                            Text(
                                text = "سؤال جديد",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = RoyalBlue,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }

            Text(
                text = room.activeQuestion,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                color = SlateText
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                room.quizOptions.forEachIndexed { idx, optText ->
                    val isPicked = myAnswerIdx == idx
                    val isCorrectOpt = room.correctOptionIndex >= 0 && idx.toLong() == room.correctOptionIndex
                    val bgColor = when {
                        revealAnswers && isCorrectOpt -> EmeraldGreenContainer
                        revealAnswers && isPicked && !isCorrectOpt -> DangerRedContainer
                        isPicked -> RoyalBlueContainer
                        else -> InputBackground
                    }
                    val borderColor = when {
                        revealAnswers && isCorrectOpt -> EmeraldGreen
                        revealAnswers && isPicked && !isCorrectOpt -> DangerRed
                        isPicked -> RoyalBlue
                        else -> DividerGray
                    }
                    Surface(
                        onClick = {
                            if (!hasAnswered && !roundExpired && !room.isStopped()) {
                                onSelectOption(idx)
                            }
                        },
                        color = bgColor,
                        border = BorderStroke(1.dp, borderColor),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 44.dp)
                            .testTag("quiz_option_$idx")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${idx + 1}. $optText",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = if (isPicked || (revealAnswers && isCorrectOpt)) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = SlateText,
                                modifier = Modifier.weight(1f)
                            )
                            if (revealAnswers && isCorrectOpt) {
                                Icon(Icons.Filled.Check, contentDescription = "صحيح", tint = EmeraldGreen, modifier = Modifier.size(16.dp))
                            } else if (revealAnswers && isPicked) {
                                Icon(Icons.Filled.Close, contentDescription = "اختيارك", tint = DangerRed, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }

            val totalAnswers = room.quizAnswers.size
            if (totalAnswers > 0) {
                Text(
                    text = "عدد المجيبين في هذه الجولة: $totalAnswers",
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedSlate
                )
            }
        }
    }
}
