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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import android.widget.Toast
import com.example.R
import com.example.model.AlgerianData
import com.example.model.CohortMessage
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.ui.components.FullscreenImageViewerDialog
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DividerGray
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueContainer
import com.example.ui.theme.SlateText
import com.example.ui.theme.StudioBg
import com.example.ui.theme.WarningAmberBorder
import com.example.ui.theme.WarningAmberContainer
import com.example.ui.theme.formatChatTimeAr
import com.example.util.VoicePlayerController
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GeneralChatScreen(
    currentUser: UserProfile,
    activeCohortId: String,
    messagesState: UiState<List<CohortMessage>>,
    onBack: () -> Unit,
    onSelectCohort: (String) -> Unit,
    onSendMessage: (content: String, imageBase64: String, reply: PendingChatReply?, onSent: () -> Unit) -> Unit,
    onReactMessage: (CohortMessage, String) -> Unit,
    onDeleteMessage: (String) -> Unit,
    onAuthorClick: (String) -> Unit,
    onReportMessage: (CohortMessage) -> Unit,
    isRestricted: Boolean = false,
    restrictionBannerText: String = "",
    onOpenAppealClick: (() -> Unit)? = null,
    onReportImage: (CohortMessage) -> Unit = {},
    hasMoreOlder: Boolean = false,
    isLoadingOlder: Boolean = false,
    onLoadOlder: () -> Unit = {},
    onSendVoice: ((audioBase64: String, durationSec: Long, reply: PendingChatReply?, onSent: () -> Unit) -> Unit)? = null,
    isAdmin: Boolean = false
) {
    val context = LocalContext.current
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

    val isCohortBlockedForStudent =
        !isAdmin &&
            !currentUser.isTeacherRole &&
            currentUser.cohortKey.isNotBlank() &&
            activeCohortId != currentUser.cohortKey

    Scaffold(
        containerColor = StudioBg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        val effectiveCohort = if (!isAdmin && !currentUser.isTeacherRole && currentUser.cohortKey.isNotBlank()) {
                            currentUser.cohortKey
                        } else activeCohortId
                        MessengerTopBarHeader(
                            title = if (isAdmin) "الدردشة العامة (مراقبة)" else "الدردشة العامة",
                            subtitle = "${AlgerianData.cohortLabel(effectiveCohort)} • نشط الآن",
                            icon = Icons.Filled.Forum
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
            if (!isRestricted && !isCohortBlockedForStudent) {
                MessengerChatComposer(
                    value = messageText,
                    onValueChange = { if (it.length <= 1500) messageText = it },
                    placeholder = "رسالة...",
                    inputTag = "general_chat_input",
                    sendButtonTag = "send_general_chat_button",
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
            // Mandatory Legal & Anti-Violence/Harassment Warning Banner
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .testTag("legal_chat_warning_banner"),
                color = WarningAmberContainer,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.2.dp, WarningAmberBorder)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Gavel,
                        contentDescription = "تنبيه قانوني",
                        tint = DangerRed,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = stringResource(R.string.legal_chat_warning),
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = Color(0xFF7C2D12)
                    )
                }
            }

            if (currentUser.isTeacherRole || isAdmin) {
                Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)) {
                    SelectorDropdown(
                        label = if (isAdmin) "تبديل الشعبة / السنة (وضع المراقبة)" else "تغيير الشعبة / السنة (للأساتذة)",
                        selectedText = AlgerianData.cohortLabel(activeCohortId),
                        options = AlgerianData.allChatCohorts.map { it.labelAr },
                        onOptionSelected = { idx ->
                            onSelectCohort(AlgerianData.allChatCohorts[idx].id)
                        },
                        testTag = "teacher_cohort_selector"
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                if (isCohortBlockedForStudent) {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = null,
                            tint = DangerRed,
                            modifier = Modifier.size(44.dp)
                        )
                        Text(
                            text = "الدردشة مقفلة لمستواك وشعبتك فقط",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = SlateText
                        )
                        Text(
                            text = "لا يمكنك دخول مجموعة مستوى أو شعبة أخرى. يمكنك العودة إلى دردشة ${AlgerianData.cohortLabel(currentUser.cohortKey)}.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedSlate
                        )
                        OutlinedButton(onClick = { onSelectCohort(currentUser.cohortKey) }) {
                            Text("فتح مجموعتي (${AlgerianData.cohortLabel(currentUser.cohortKey)})", color = RoyalBlue)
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
                                    text = "مرحباً بك في الدردشة العامة",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = SlateText
                                )
                                Text(
                                    text = "لا توجد رسائل بعد. ابدأ النقاش العلمي باحترام!",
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
                                        wilayaOrRole = msg.authorWilaya,
                                        content = msg.content,
                                        imageBase64 = msg.imageBase64,
                                        replyToAuthorName = msg.replyToAuthorName,
                                        replyToPreview = msg.replyToPreview,
                                        reactions = msg.reactions,
                                        timestampLabel = formatChatTimeAr(msg.createdAt),
                                        isMine = isMine,
                                        showAvatarAndHeader = showAvatarAndHeader,
                                        reportButtonTag = "report_chat_msg_${msg.id}",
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
