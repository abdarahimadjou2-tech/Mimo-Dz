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
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.PrivateRoom
import com.example.model.RoomMessage
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DangerRed
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SlateText
import com.example.ui.theme.SurfaceBackground
import com.example.ui.theme.VerifiedTeacherBadge
import com.example.ui.theme.formatTimestampAr

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoomDetailScreen(
    currentUser: UserProfile,
    roomState: UiState<PrivateRoom?>,
    messagesState: UiState<List<RoomMessage>>,
    onBack: () -> Unit,
    onAddStudentById: (PrivateRoom, String, () -> Unit) -> Unit,
    onLeaveRoom: (PrivateRoom) -> Unit,
    onSendMessage: (PrivateRoom, String, () -> Unit) -> Unit,
    onReportMessage: (RoomMessage) -> Unit
) {
    var messageInput by remember { mutableStateOf("") }
    var showAddStudentDialog by remember { mutableStateOf(false) }
    var showLeaveRoomDialog by remember { mutableStateOf(false) }

    val room = (roomState as? UiState.Success)?.data

    Scaffold(
        containerColor = SurfaceBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = room?.title ?: "غرفة الأستاذ",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = SlateText
                        )
                        if (room != null) {
                            Text(
                                text = "${room.subject} • ${room.memberIds.size} أعضاء",
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedSlate
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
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
                                text = "+ إضافة تلميذ عبر ID",
                                style = MaterialTheme.typography.labelMedium,
                                color = EmeraldGreen
                            )
                        }
                    } else if (room != null && currentUser.uid in room.memberIds) {
                        IconButton(
                            onClick = { showLeaveRoomDialog = true },
                            modifier = Modifier.testTag("leave_room_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                                contentDescription = "مغادرة الغرفة",
                                tint = DangerRed
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CardWhite)
            )
        },
        bottomBar = {
            if (room != null) {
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
                            value = messageInput,
                            onValueChange = { if (it.length <= 3000) messageInput = it },
                            placeholder = { Text("اكتب درساً، ملخصاً، أو سؤالاً...") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("room_message_input"),
                            maxLines = 4,
                            shape = RoundedCornerShape(24.dp)
                        )
                        IconButton(
                            onClick = {
                                if (messageInput.isNotBlank()) {
                                    onSendMessage(room, messageInput) { messageInput = "" }
                                }
                            },
                            enabled = messageInput.isNotBlank(),
                            modifier = Modifier.testTag("send_room_message_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "إرسال",
                                tint = if (messageInput.isNotBlank()) RoyalBlue else MutedSlate
                            )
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
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "ابدأ المحادثة التعليمية داخل الغرفة",
                                style = MaterialTheme.typography.titleMedium,
                                color = SlateText
                            )
                            Text(
                                text = "يمكن للأستاذ مشاركة التوجيهات والدروس هنا",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedSlate
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(12.dp),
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
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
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
                                            }
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    text = formatTimestampAr(msg.createdAt),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MutedSlate
                                                )
                                                IconButton(
                                                    onClick = { onReportMessage(msg) },
                                                    modifier = Modifier.size(32.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Outlined.Flag,
                                                        contentDescription = "إبلاغ",
                                                        tint = MutedSlate,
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
            title = { Text("مغادرة الغرفة") },
            text = {
                Text(
                    "هل تريد مغادرة غرفة «${room.title}»؟ يمكنك الانضمام مجدداً فقط إذا أعاد الأستاذ إضافتك.",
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
