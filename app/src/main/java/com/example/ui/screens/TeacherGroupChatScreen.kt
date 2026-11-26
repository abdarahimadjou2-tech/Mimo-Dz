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
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.School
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
import com.example.ui.theme.SlateText
import com.example.ui.theme.WarningAmberContainer
import com.example.ui.theme.formatChatTimeAr

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeacherGroupChatScreen(
    currentUser: UserProfile,
    messagesState: UiState<List<CohortMessage>>,
    onBack: () -> Unit,
    onSelectGroup: (subject: String, levelCode: String) -> Unit,
    onSendMessage: (content: String, imageBase64: String, reply: PendingChatReply?, onSent: () -> Unit) -> Unit,
    onReactMessage: (CohortMessage, String) -> Unit,
    onDeleteMessage: (String) -> Unit,
    onAuthorClick: (String) -> Unit,
    onReportMessage: (CohortMessage) -> Unit,
    onReportImage: (CohortMessage) -> Unit,
    isRestricted: Boolean = false,
    restrictionBannerText: String = "",
    onOpenAppealClick: (() -> Unit)? = null
) {
    var selectedSubject by remember(currentUser.subject) {
        mutableStateOf(currentUser.subject.ifBlank { AlgerianData.subjects.first() })
    }
    val initialLevel = remember(currentUser.level, currentUser.cycle) {
        currentUser.level.ifBlank { if (currentUser.cycle == "متوسط") "4AM" else "3AS" }
    }
    var selectedLevelCode by remember(initialLevel) { mutableStateOf(initialLevel) }

    var messageText by remember { mutableStateOf("") }
    var attachedImageBase64 by remember { mutableStateOf("") }
    var replyTarget by remember { mutableStateOf<PendingChatReply?>(null) }
    var previewImageMsg by remember { mutableStateOf<CohortMessage?>(null) }
    val listState = rememberLazyListState()

    LaunchedEffect(selectedSubject, selectedLevelCode) {
        onSelectGroup(selectedSubject, selectedLevelCode)
    }

    val loadedMessages = (messagesState as? UiState.Success)?.data.orEmpty()
    LaunchedEffect(loadedMessages.size) {
        if (loadedMessages.isNotEmpty()) {
            listState.animateScrollToItem(loadedMessages.lastIndex)
        }
    }

    Scaffold(
        containerColor = Color.White,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        MessengerTopBarHeader(
                            title = "مجموعة الأساتذة",
                            subtitle = AlgerianData.teacherGroupLabel(selectedSubject, selectedLevelCode),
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
                    placeholder = "شارك موضوعاً أو فكرة مع زملائك الأساتذة...",
                    inputTag = "teacher_group_chat_input",
                    sendButtonTag = "send_teacher_group_button",
                    selectedImageBase64 = attachedImageBase64,
                    onImageSelected = { attachedImageBase64 = it },
                    replyTarget = replyTarget,
                    onClearReply = { replyTarget = null },
                    onSend = {
                        if (messageText.isNotBlank() || attachedImageBase64.isNotBlank()) {
                            onSendMessage(messageText, attachedImageBase64, replyTarget) {
                                messageText = ""
                                attachedImageBase64 = ""
                                replyTarget = null
                            }
                        }
                    },
                    onQuickLike = {
                        onSendMessage("❤️", "", null) {}
                    }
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
            // Teachers-only notice + Subject & Level switchers
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                color = EmeraldGreenContainer,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, EmeraldGreen.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.School,
                        contentDescription = null,
                        tint = EmeraldGreen,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "مساحة حصرية للأساتذة حسب المادة والمستوى لتنسيق الدروس والمواضيع (غير مرئية للتلاميذ).",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = Color(0xFF065F46)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    SelectorDropdown(
                        label = "المادة",
                        selectedText = selectedSubject,
                        options = AlgerianData.subjects,
                        onOptionSelected = { idx ->
                            selectedSubject = AlgerianData.subjects[idx]
                        },
                        testTag = "teacher_group_subject_dropdown"
                    )
                }
                Box(modifier = Modifier.weight(1f)) {
                    SelectorDropdown(
                        label = "المستوى",
                        selectedText = AlgerianData.levelLabelAr(selectedLevelCode),
                        options = AlgerianData.levels.map { it.labelAr },
                        onOptionSelected = { idx ->
                            selectedLevelCode = AlgerianData.levels[idx].code
                        },
                        testTag = "teacher_group_level_dropdown"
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
                                    text = AlgerianData.teacherGroupLabel(selectedSubject, selectedLevelCode),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = SlateText
                                )
                                Text(
                                    text = "لا توجد رسائل بعد. شارك ملخصاً أو نموذج امتحان مع أساتذة نفس التخصص!",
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
                                itemsIndexed(messagesState.data, key = { _, item -> item.id }) { idx, msg ->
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
                                                preview = msg.content.ifBlank { "📷 صورة" }
                                            )
                                        },
                                        onDeleteClick = if (isMine) {
                                            { onDeleteMessage(msg.id) }
                                        } else null,
                                        onReportImage = if (msg.imageBase64.isNotBlank()) {
                                            { onReportImage(msg) }
                                        } else null,
                                        onReportClick = { onReportMessage(msg) }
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
