package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import com.example.model.AlgerianData
import com.example.model.CohortMessage
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.ui.components.FullscreenImageViewerDialog
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DividerGray
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldGreenContainer
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueContainer
import com.example.ui.theme.SlateText
import com.example.ui.theme.StudioBg
import com.example.ui.theme.WarningAmberContainer
import com.example.ui.theme.formatChatTimeAr
import com.example.util.VoicePlayerController
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeacherGroupChatScreen(
    currentUser: UserProfile,
    messagesState: UiState<List<CohortMessage>>,
    onBack: () -> Unit,
    onSelectGroup: (subject: String, cycle: String) -> Unit,
    onSendMessage: (content: String, imageBase64: String, reply: PendingChatReply?, onSent: () -> Unit) -> Unit,
    onReactMessage: (CohortMessage, String) -> Unit,
    onDeleteMessage: (String) -> Unit,
    onAuthorClick: (String) -> Unit,
    onReportMessage: (CohortMessage) -> Unit,
    onReportImage: (CohortMessage) -> Unit,
    isRestricted: Boolean = false,
    restrictionBannerText: String = "",
    onOpenAppealClick: (() -> Unit)? = null,
    hasMoreOlder: Boolean = false,
    isLoadingOlder: Boolean = false,
    onLoadOlder: () -> Unit = {},
    onSendVoice: ((audioBase64: String, durationSec: Long, reply: PendingChatReply?, onSent: () -> Unit) -> Unit)? = null,
    isAdmin: Boolean = false,
    initialSubject: String = "",
    initialCycle: String = ""
) {
    val context = LocalContext.current
    var selectedSubject by remember(currentUser.subject, initialSubject, isAdmin) {
        mutableStateOf(
            if (isAdmin && initialSubject.isNotBlank()) initialSubject
            else currentUser.subject.ifBlank { AlgerianData.subjects.first() }
        )
    }
    var selectedCycle by remember(currentUser.cycle, initialCycle, isAdmin) {
        mutableStateOf(
            when {
                isAdmin && initialCycle in AlgerianData.teacherCycles -> initialCycle
                currentUser.cycle == "متوسط" -> "متوسط"
                else -> "ثانوي"
            }
        )
    }

    var messageText by remember { mutableStateOf("") }
    var attachedImageBase64 by remember { mutableStateOf("") }
    var replyTarget by remember { mutableStateOf<PendingChatReply?>(null) }
    var previewImageMsg by remember { mutableStateOf<CohortMessage?>(null) }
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

    LaunchedEffect(selectedSubject, selectedCycle) {
        onSelectGroup(selectedSubject, selectedCycle)
    }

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
                            title = if (isAdmin) "مجموعات الأساتذة (مراقبة)" else "مجموعة الأساتذة",
                            subtitle = AlgerianData.teacherGroupLabel(selectedSubject, selectedCycle),
                            icon = Icons.Filled.MenuBook,
                            isVerifiedTeacher = true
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
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = CardWhite)
                )
                HorizontalDivider(color = DividerGray)
            }
        },
        bottomBar = {
            if (!isRestricted) {
                MessengerChatComposer(
                    value = messageText,
                    onValueChange = { if (it.length <= 1500) messageText = it },
                    placeholder = "شارك موضوعاً أو فكرة مع أساتذة $selectedSubject...",
                    inputTag = "teacher_group_chat_input",
                    sendButtonTag = "send_teacher_group_button",
                    selectedImageBase64 = attachedImageBase64,
                    onImageSelected = { attachedImageBase64 = it },
                    replyTarget = replyTarget,
                    onClearReply = { replyTarget = null },
                    onSend = {
                        val txt = messageText
                        val img = attachedImageBase64
                        val rep = replyTarget
                        if (txt.isNotBlank() || img.isNotBlank()) {
                            onSendMessage(txt, img, rep) {
                                messageText = ""
                                attachedImageBase64 = ""
                                replyTarget = null
                            }
                        }
                    },
                    onQuickLike = {
                        onSendMessage("❤️", "", null) {}
                    },
                    onSendVoice = if (onSendVoice != null) {
                        { audioB64, durSec ->
                            val rep = replyTarget
                            onSendVoice(audioB64, durSec, rep) {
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (isAdmin) {
                Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                    SelectorDropdown(
                        label = "اختيار مادة لمراقبة مجموعة الأساتذة (إدارة)",
                        selectedText = selectedSubject,
                        options = AlgerianData.subjects,
                        onOptionSelected = { idx ->
                            selectedSubject = AlgerianData.subjects[idx]
                        },
                        testTag = "admin_teacher_group_subject_selector"
                    )
                }
            } else {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("teacher_locked_subject_badge"),
                    color = EmeraldGreenContainer,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, EmeraldGreen.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.School,
                            contentDescription = null,
                            tint = EmeraldGreen,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "مادتك المخصصة: $selectedSubject",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFF065F46)
                            )
                            Text(
                                text = "مساحة حصرية لأساتذة هذه المادة فقط (الطور المتوسط أو الثانوي).",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF065F46)
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AlgerianData.teacherCycles.forEach { cycleOption ->
                    val isSelected = selectedCycle == cycleOption
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedCycle = cycleOption },
                        label = {
                            Text(
                                text = AlgerianData.teacherCycleLabelAr(cycleOption),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldGreen,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("teacher_cycle_$cycleOption")
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                when (messagesState) {
                    is UiState.Loading -> {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.Center),
                            color = EmeraldGreen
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
                                    text = AlgerianData.teacherGroupLabel(selectedSubject, selectedCycle),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = SlateText
                                )
                                Text(
                                    text = "لا توجد رسائل بعد. شارك ملخصاً أو نموذج امتحان مع أساتذة نفس المادة!",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MutedSlate
                                )
                            }
                        } else {
                            LazyColumn(
                                state = listState,
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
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
                                                    color = EmeraldGreen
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
                                        wilayaOrRole = msg.authorWilaya.ifBlank { "أستاذ" },
                                        content = msg.content,
                                        imageBase64 = msg.imageBase64,
                                        replyToAuthorName = msg.replyToAuthorName,
                                        replyToPreview = msg.replyToPreview,
                                        reactions = msg.reactions,
                                        timestampLabel = formatChatTimeAr(msg.createdAt),
                                        isMine = isMine,
                                        showAvatarAndHeader = showAvatarAndHeader,
                                        reportButtonTag = "report_tg_msg_${msg.id}",
                                        onAuthorClick = if (!isMine) {
                                            { onAuthorClick(msg.authorId) }
                                        } else null,
                                        onImagePreview = { _, _ -> previewImageMsg = msg },
                                        onReact = { emoji -> onReactMessage(msg, emoji) },
                                        onReplyClick = {
                                            replyTarget = PendingChatReply(
                                                messageId = msg.id,
                                                authorName = msg.authorName,
                                                preview = msg.content.ifBlank {
                                                    if (msg.hasVoiceNote()) "🎤 رسالة صوتية" else "📷 صورة"
                                                }
                                            )
                                        },
                                        onDeleteClick = if (isMine || isAdmin) {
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
}
