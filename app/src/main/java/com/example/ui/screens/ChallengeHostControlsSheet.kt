package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.PauseCircle
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.ChallengeRoom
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
import com.example.ui.theme.UserAvatar
import com.example.util.ImageCompressionPreset
import com.example.util.compressImageWithStats
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChallengeHostControlsSheet(
    room: ChallengeRoom,
    onDismiss: () -> Unit,
    onToggleGlobalMicLock: (Boolean) -> Unit,
    onToggleRoomActive: (Boolean) -> Unit,
    onBroadcastPublicCall: () -> Unit,
    onUpdateTopicImage: (String) -> Unit,
    onApproveSpeakRequest: (String) -> Unit,
    onRejectSpeakRequest: (String) -> Unit,
    onToggleSpeakerMicMute: (uid: String, mute: Boolean) -> Unit,
    onDemoteSpeakerToViewer: (String) -> Unit,
    onKickParticipant: (String) -> Unit,
    onDeleteRoom: () -> Unit,
    onLaunchQuizRound: (question: String, options: List<String>, correctIndex: Int, durationSec: Long) -> Unit = { _, _, _, _ -> },
    onAwardPoints: (uid: String, delta: Long) -> Unit = { _, _ -> }
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var confirmDelete by remember { mutableStateOf(false) }
    var showQuizDialog by remember { mutableStateOf(false) }

    val topicPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val res = compressImageWithStats(context, uri, ImageCompressionPreset.AD_HD)
                if (res != null) {
                    onUpdateTopicImage(res.base64)
                } else {
                    Toast.makeText(context, "تعذر تجهيز الصورة", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = CardWhite
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Text(
                    text = "إدارة غرفة التحدي",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = SlateText
                )
            }

            // Primary Room Moderation Controls
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onToggleGlobalMicLock(!room.micLockedAll) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (room.micLockedAll) EmeraldGreen else Color(0xFFD97706)
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("host_toggle_mic_lock")
                        ) {
                            Icon(
                                imageVector = if (room.micLockedAll) Icons.Filled.Mic else Icons.Filled.MicOff,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (room.micLockedAll) "فتح المايك" else "قفل المايك للجميع", maxLines = 1)
                        }

                        Button(
                            onClick = { onToggleRoomActive(room.isStopped()) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (room.isStopped()) EmeraldGreen else DangerRed
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("host_toggle_room_status")
                        ) {
                            Icon(
                                imageVector = if (room.isStopped()) Icons.Filled.PlayCircle else Icons.Filled.PauseCircle,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (room.isStopped()) "تشغيل الغرفة" else "إيقاف الغرفة", maxLines = 1)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                topicPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("host_change_topic_image")
                        ) {
                            Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("تغيير صورة الموضوع", maxLines = 1)
                        }

                        OutlinedButton(
                            onClick = onBroadcastPublicCall,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("host_broadcast_public_call")
                        ) {
                            Icon(Icons.Filled.Campaign, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("إرسال نداء للعامة", maxLines = 1)
                        }
                    }

                    Button(
                        onClick = { showQuizDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("host_launch_quiz_button")
                    ) {
                        Icon(Icons.Filled.Quiz, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("طرح سؤال مسابقة مباشر (موقوت + XP)", maxLines = 1)
                    }
                }
            }

            // Stage Requests Section
            if (room.requestSpeakerIds.isNotEmpty()) {
                item {
                    HorizontalDivider(color = DividerGray)
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = "طلبات الصعود للمشاركة (${room.requestSpeakerIds.size})",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = RoyalBlue
                    )
                }
                items(room.requestSpeakerIds, key = { "req_$it" }) { reqUid ->
                    val name = room.participantNames[reqUid].orEmpty().ifBlank { "مستخدم" }
                    val verified = room.participantVerified[reqUid] == true
                    Surface(
                        color = RoyalBlueContainer.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            UserAvatar(fullName = name, isTeacher = verified, size = 34.dp)
                            Text(
                                text = name,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = SlateText,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            IconButton(
                                onClick = { onApproveSpeakRequest(reqUid) },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("approve_speak_$reqUid")
                            ) {
                                Surface(
                                    color = EmeraldGreen,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = "قبول الصعود",
                                        tint = Color.White,
                                        modifier = Modifier.padding(6.dp)
                                    )
                                }
                            }
                            IconButton(
                                onClick = { onRejectSpeakRequest(reqUid) },
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("reject_speak_$reqUid")
                            ) {
                                Surface(
                                    color = DangerRedContainer,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = "رفض الطلب",
                                        tint = DangerRed,
                                        modifier = Modifier.padding(6.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Speakers Management
            item {
                HorizontalDivider(color = DividerGray)
                Spacer(modifier = Modifier.size(6.dp))
                Text(
                    text = "المتحدثون على المنصة (${room.speakerIds.size})",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = SlateText
                )
            }
            items(room.speakerIds, key = { "spk_$it" }) { uid ->
                val name = room.participantNames[uid].orEmpty().ifBlank { if (uid == room.hostId) room.hostName else "مشارك" }
                val verified = room.participantVerified[uid] == true
                val isSelfHost = uid == room.hostId
                val isMuted = uid in room.mutedSpeakerIds
                Surface(
                    color = InputBackground,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        UserAvatar(fullName = name, isTeacher = verified, size = 34.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = name,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = SlateText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (isSelfHost) "صاحب الغرفة" else if (isMuted) "مايك مكتوم" else "متحدث",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isMuted) DangerRed else MutedSlate
                            )
                        }
                        IconButton(
                            onClick = { onAwardPoints(uid, 5L) },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("award_points_$uid")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.EmojiEvents,
                                contentDescription = "منح +5 نقاط",
                                tint = Color(0xFFD97706)
                            )
                        }
                        if (!isSelfHost) {
                            IconButton(
                                onClick = { onToggleSpeakerMicMute(uid, !isMuted) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = if (isMuted) Icons.Filled.MicOff else Icons.Filled.Mic,
                                    contentDescription = if (isMuted) "فتح المايك" else "كتم المايك",
                                    tint = if (isMuted) DangerRed else EmeraldGreen
                                )
                            }
                            IconButton(
                                onClick = { onDemoteSpeakerToViewer(uid) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ArrowDownward,
                                    contentDescription = "إنزال للمشاهدة",
                                    tint = RoyalBlue
                                )
                            }
                            IconButton(
                                onClick = { onKickParticipant(uid) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Block,
                                    contentDescription = "طرد من الغرفة",
                                    tint = DangerRed
                                )
                            }
                        }
                    }
                }
            }

            // Viewers Management
            if (room.viewerIds.isNotEmpty()) {
                item {
                    HorizontalDivider(color = DividerGray)
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = "المشاهدون (${room.viewerIds.size})",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = SlateText
                    )
                }
                items(room.viewerIds, key = { "vw_$it" }) { uid ->
                    val name = room.participantNames[uid].orEmpty().ifBlank { "مشاهد" }
                    val verified = room.participantVerified[uid] == true
                    Surface(
                        color = InputBackground,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            UserAvatar(fullName = name, isTeacher = verified, size = 32.dp)
                            Text(
                                text = name,
                                style = MaterialTheme.typography.bodyMedium,
                                color = SlateText,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            IconButton(
                                onClick = { onApproveSpeakRequest(uid) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = "ترقية كمتحدث",
                                    tint = EmeraldGreen
                                )
                            }
                            IconButton(
                                onClick = { onKickParticipant(uid) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Block,
                                    contentDescription = "طرد من الغرفة",
                                    tint = DangerRed
                                )
                            }
                        }
                    }
                }
            }

            // Delete Room Danger Action
            item {
                HorizontalDivider(color = DividerGray)
                OutlinedButton(
                    onClick = { confirmDelete = true },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = DangerRed),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("host_delete_challenge_room")
                ) {
                    Icon(Icons.Filled.DeleteForever, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("حذف الغرفة نهائياً")
                }
            }
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("حذف غرفة التحدي؟") },
            text = { Text("سيتم إغلاق الغرفة وإلغاء رمز الدعوة نهائياً لجميع المشاركين.") },
            confirmButton = {
                Button(
                    onClick = {
                        confirmDelete = false
                        onDeleteRoom()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
                ) {
                    Text("نعم، حذف")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) {
                    Text("إلغاء")
                }
            }
        )
    }

    if (showQuizDialog) {
        LaunchChallengeQuizDialog(
            onDismiss = { showQuizDialog = false },
            onLaunch = { q, opts, correctIdx, dur ->
                onLaunchQuizRound(q, opts, correctIdx, dur)
                showQuizDialog = false
                onDismiss()
            }
        )
    }
}

@Composable
fun LaunchChallengeQuizDialog(
    onDismiss: () -> Unit,
    onLaunch: (question: String, options: List<String>, correctIndex: Int, durationSec: Long) -> Unit
) {
    var question by remember { mutableStateOf("") }
    var opt1 by remember { mutableStateOf("") }
    var opt2 by remember { mutableStateOf("") }
    var opt3 by remember { mutableStateOf("") }
    var opt4 by remember { mutableStateOf("") }
    var correctIdx by remember { mutableIntStateOf(0) }
    var durationSec by remember { mutableLongStateOf(60L) }

    val cleanedOptions = listOf(opt1, opt2, opt3, opt4).map { it.trim() }.filter { it.isNotBlank() }
    val valid = question.trim().length >= 3 && cleanedOptions.size >= 2

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "إطلاق سؤال مسابقة مباشر",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = question,
                    onValueChange = { if (it.length <= 240) question = it },
                    label = { Text("نص السؤال أو التمرين السريع") },
                    maxLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quiz_question_input")
                )

                Text(
                    text = "الخيارات (اختر الدائرة بجانب الإجابة الصحيحة):",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = SlateText
                )

                listOf(
                    0 to (opt1 to { v: String -> if (v.length <= 90) opt1 = v }),
                    1 to (opt2 to { v: String -> if (v.length <= 90) opt2 = v }),
                    2 to (opt3 to { v: String -> if (v.length <= 90) opt3 = v }),
                    3 to (opt4 to { v: String -> if (v.length <= 90) opt4 = v })
                ).forEach { (idx, pair) ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = correctIdx == idx,
                            onClick = { correctIdx = idx }
                        )
                        OutlinedTextField(
                            value = pair.first,
                            onValueChange = pair.second,
                            label = { Text("الخيار ${idx + 1}" + if (idx >= 2) " (اختياري)" else "") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Text(
                    text = "مدة الجولة:",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = SlateText
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(30L, 60L, 90L).forEach { sec ->
                        FilterChip(
                            selected = durationSec == sec,
                            onClick = { durationSec = sec },
                            label = { Text("${sec}ث") }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val rawOpts = listOf(opt1, opt2, opt3, opt4)
                    val nonEmpty = mutableListOf<String>()
                    var mappedCorrect = -1
                    rawOpts.forEachIndexed { rawI, rawText ->
                        val cleaned = rawText.trim()
                        if (cleaned.isNotBlank()) {
                            if (rawI == correctIdx) mappedCorrect = nonEmpty.size
                            nonEmpty.add(cleaned)
                        }
                    }
                    onLaunch(question, nonEmpty, mappedCorrect, durationSec)
                },
                enabled = valid,
                colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                modifier = Modifier.testTag("confirm_launch_quiz_button")
            ) {
                Text("إطلاق الجولة الآن")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء")
            }
        }
    )
}
