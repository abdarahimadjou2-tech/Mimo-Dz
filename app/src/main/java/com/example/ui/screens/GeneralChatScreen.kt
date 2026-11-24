package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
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
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SlateText
import com.example.ui.theme.SurfaceBackground
import com.example.ui.theme.VerifiedTeacherBadge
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

    Scaffold(
        containerColor = SurfaceBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "الدردشة العامة",
                            style = MaterialTheme.typography.titleLarge,
                            color = SlateText
                        )
                        Text(
                            text = AlgerianData.cohortLabel(activeCohortId),
                            style = MaterialTheme.typography.labelSmall,
                            color = RoyalBlue
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CardWhite)
            )
        },
        bottomBar = {
            Surface(
                color = CardWhite,
                shadowElevation = 4.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .imePadding()
                    .navigationBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = messageText,
                        onValueChange = { if (it.length <= 1500) messageText = it },
                        placeholder = { Text("شارك سؤالاً أو ناقش مع زملائك باحترام...") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("general_chat_input"),
                        maxLines = 3,
                        shape = RoundedCornerShape(24.dp)
                    )
                    IconButton(
                        onClick = {
                            if (messageText.isNotBlank()) {
                                onSendMessage(messageText) { messageText = "" }
                            }
                        },
                        enabled = messageText.isNotBlank(),
                        modifier = Modifier.testTag("send_general_chat_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "إرسال",
                            tint = if (messageText.isNotBlank()) RoyalBlue else MutedSlate
                        )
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
                border = BorderStroke(1.5.dp, WarningAmberBorder)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Gavel,
                        contentDescription = "تنبيه قانوني",
                        tint = DangerRed,
                        modifier = Modifier.size(26.dp)
                    )
                    Text(
                        text = stringResource(R.string.legal_chat_warning),
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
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
                            Text(
                                text = "لا توجد رسائل بعد. ابدأ النقاش العلمي باحترام!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedSlate,
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .padding(24.dp)
                            )
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(messagesState.data, key = { it.id }) { msg ->
                                    val isMine = msg.authorId == currentUser.uid
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (isMine) Color(0xFFE7F3FF) else CardWhite
                                        )
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Text(
                                                        text = msg.authorName,
                                                        style = MaterialTheme.typography.labelLarge.copy(
                                                            fontWeight = FontWeight.Bold
                                                        ),
                                                        color = SlateText
                                                    )
                                                    if (msg.authorVerifiedTeacher) {
                                                        VerifiedTeacherBadge(subject = "")
                                                    }
                                                    if (msg.authorWilaya.isNotBlank()) {
                                                        Text(
                                                            text = "• ${msg.authorWilaya}",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MutedSlate
                                                        )
                                                    }
                                                }
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text(
                                                        text = formatTimestampAr(msg.createdAt),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MutedSlate
                                                    )
                                                    IconButton(
                                                        onClick = { onReportMessage(msg) },
                                                        modifier = Modifier
                                                            .size(32.dp)
                                                            .testTag("report_chat_msg_${msg.id}")
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Outlined.Flag,
                                                            contentDescription = "إبلاغ",
                                                            tint = DangerRed.copy(alpha = 0.75f),
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                    }
                                                }
                                            }
                                            Text(
                                                text = msg.content,
                                                style = MaterialTheme.typography.bodyLarge,
                                                color = SlateText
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
}
