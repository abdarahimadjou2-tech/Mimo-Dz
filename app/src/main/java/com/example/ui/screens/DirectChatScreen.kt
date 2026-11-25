package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import com.example.model.DirectConversation
import com.example.model.DirectMessage
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.ui.components.FullscreenImageViewerDialog
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DividerGray
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SlateText
import com.example.ui.theme.UserAvatar
import com.example.ui.theme.formatChatTimeAr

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
    onReportMessage: (DirectMessage) -> Unit
) {
    var messageText by remember { mutableStateOf("") }
    var attachedImageBase64 by remember { mutableStateOf("") }
    var replyTarget by remember { mutableStateOf<PendingChatReply?>(null) }
    var previewImagePair by remember { mutableStateOf<Pair<String, String>?>(null) }
    val listState = rememberLazyListState()

    val conv = (conversationState as? UiState.Success)?.data
    val peerUid = conv?.participantIds?.firstOrNull { it != currentUser.uid }.orEmpty()
    val peerName = conv?.participantNames?.get(peerUid).orEmpty().ifBlank { "محادثة خاصة" }
    val peerVerified = conv?.participantVerified?.get(peerUid) == true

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
                            title = peerName,
                            subtitle = if (peerVerified) "أستاذ موثق • نشط الآن" else "محادثة خاصة • نشط",
                            avatarName = peerName,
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
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = CardWhite)
                )
                HorizontalDivider(color = DividerGray)
            }
        },
        bottomBar = {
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
                    if (messageText.isNotBlank() || attachedImageBase64.isNotBlank()) {
                        onSendMessage(peerUid, messageText, attachedImageBase64, replyTarget) {
                            messageText = ""
                            attachedImageBase64 = ""
                            replyTarget = null
                        }
                    }
                },
                onQuickLike = {
                    onSendMessage(peerUid, "❤️", "", null) {}
                }
            )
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
                                size = 76.dp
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
                            itemsIndexed(messagesState.data, key = { _, item -> item.id }) { idx, msg ->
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
                                    reportButtonTag = "report_dm_msg_${msg.id}",
                                    onAuthorClick = if (!isMine && peerUid.isNotBlank()) {
                                        { onPeerProfileClick(peerUid) }
                                    } else null,
                                    onImagePreview = { b64, title -> previewImagePair = b64 to title },
                                    onReact = { emoji -> onReactMessage(msg, emoji) },
                                    onReplyClick = {
                                        replyTarget = PendingChatReply(
                                            messageId = msg.id,
                                            authorName = msg.senderName,
                                            preview = msg.content.ifBlank { "📷 صورة" }
                                        )
                                    },
                                    onDeleteClick = if (isMine) {
                                        { onDeleteMessage(msg.id) }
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

    previewImagePair?.let { (b64, title) ->
        FullscreenImageViewerDialog(
            imageBase64 = b64,
            title = title,
            onDismiss = { previewImagePair = null }
        )
    }
}
