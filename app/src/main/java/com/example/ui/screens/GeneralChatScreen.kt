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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Gavel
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AlgerianData
import com.example.model.CohortMessage
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DividerGray
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SlateText
import com.example.ui.theme.WarningAmberBorder
import com.example.ui.theme.WarningAmberContainer
import com.example.ui.theme.formatTimestampAr

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GeneralChatScreen(
    currentUser: UserProfile,
    activeCohortId: String,
    messagesState: UiState<List<CohortMessage>>,
    onBack: () -> Unit,
    onSelectCohort: (String) -> Unit,
    onSendMessage: (String, () -> Unit) -> Unit,
    onReportMessage: (CohortMessage) -> Unit
) {
    var messageText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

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
                            title = "الدردشة العامة",
                            subtitle = "${AlgerianData.cohortLabel(activeCohortId)} • نشط الآن",
                            icon = Icons.Filled.Forum
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "رجوع",
                                tint = RoyalBlue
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
                onValueChange = { if (it.length <= 1500) messageText = it },
                placeholder = "رسالة...",
                inputTag = "general_chat_input",
                sendButtonTag = "send_general_chat_button",
                onSend = {
                    if (messageText.isNotBlank()) {
                        onSendMessage(messageText) { messageText = "" }
                    }
                },
                onQuickLike = {
                    onSendMessage("👍") {}
                }
            )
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

            // Allow teachers to switch cohorts to assist different levels/streams
            if (currentUser.isTeacherRole) {
                Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)) {
                    SelectorDropdown(
                        label = "تغيير الشعبة / السنة (للأساتذة)",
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
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(messagesState.data, key = { it.id }) { msg ->
                                    val isMine = msg.authorId == currentUser.uid
                                    MessengerChatBubble(
                                        authorName = msg.authorName,
                                        isVerifiedTeacher = msg.authorVerifiedTeacher,
                                        wilayaOrRole = msg.authorWilaya,
                                        content = msg.content,
                                        timestampLabel = formatTimestampAr(msg.createdAt),
                                        isMine = isMine,
                                        reportButtonTag = "report_chat_msg_${msg.id}",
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
}
