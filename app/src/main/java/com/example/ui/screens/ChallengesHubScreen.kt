package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.example.model.ChallengeRoom
import com.example.model.ChallengeRoomMode
import com.example.model.Post
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DangerRedContainer
import com.example.ui.theme.DividerGray
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldGreenContainer
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueContainer
import com.example.ui.theme.RoyalBlueDark
import com.example.ui.theme.SlateText
import com.example.ui.theme.SurfaceBackground
import com.example.ui.theme.UserAvatar
import com.example.util.rememberAsyncBase64Bitmap

@Composable
fun ChallengesHubScreen(
    currentUser: UserProfile,
    myChallengesState: UiState<List<ChallengeRoom>>,
    publicChallengesState: UiState<List<ChallengeRoom>>,
    recentPostsWithImages: List<Post>,
    isBusy: Boolean,
    onCreateChallenge: (
        title: String,
        subject: String,
        description: String,
        topicImageBase64: String,
        mode: ChallengeRoomMode,
        allowSpectators: Boolean
    ) -> Unit,
    onJoinByCode: (String) -> Unit,
    onOpenChallengeRoom: (String) -> Unit,
    onJoinPublicChallenge: (room: ChallengeRoom, asSpeaker: Boolean) -> Unit
) {
    val context = LocalContext.current
    var inviteCodeInput by remember { mutableStateOf("") }
    var showCreateDialog by remember { mutableStateOf(false) }
    var createInitialMode by remember { mutableStateOf(ChallengeRoomMode.INVITE_CODE) }

    val myRooms = (myChallengesState as? UiState.Success)?.data.orEmpty()
    val discoverPublicRooms = remember(publicChallengesState, currentUser.uid) {
        (publicChallengesState as? UiState.Success)?.data
            ?.filter { it.publicInvite && !it.isStopped() && currentUser.uid !in it.speakerIds }
            .orEmpty()
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceBackground),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Hero Create Challenge CTA Card
        item(key = "challenges_hero_cta") {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(RoyalBlueDark, RoyalBlue, Color(0xFF0E9F6E))
                            )
                        )
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            color = Color.White.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.GraphicEq,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier
                                    .padding(8.dp)
                                    .size(22.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "تحديات الدراسة والغرف الصوتية المباشرة",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            Text(
                                text = "شارك صورة موضوع، كبّر ودوّر الشاشة، وناقش زملاءك بالصوت والتعليقات",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                createInitialMode = ChallengeRoomMode.INVITE_CODE
                                showCreateDialog = true
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = RoyalBlueDark
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("create_code_challenge_button")
                        ) {
                            Icon(Icons.Filled.Key, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "تحدي برمز",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1
                            )
                        }

                        Button(
                            onClick = {
                                createInitialMode = ChallengeRoomMode.PUBLIC_CALL
                                showCreateDialog = true
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF064E3B),
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("create_public_challenge_button")
                        ) {
                            Icon(Icons.Filled.Campaign, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "نداء للعامة",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // Join by Invite Code Card
        item(key = "join_by_code_card") {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, DividerGray, RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "الانضمام عبر رمز الدعوة",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = SlateText
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = inviteCodeInput,
                            onValueChange = { raw ->
                                val cleaned = raw.uppercase().filter { it.isLetterOrDigit() }.take(12)
                                inviteCodeInput = cleaned
                            },
                            placeholder = { Text("أدخل الرمز (مثال: K8M4P2)") },
                            singleLine = true,
                            leadingIcon = {
                                Icon(Icons.Filled.Key, contentDescription = null, tint = RoyalBlue)
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("challenge_invite_code_input")
                        )
                        Button(
                            onClick = {
                                if (inviteCodeInput.length >= 4 && !isBusy) {
                                    onJoinByCode(inviteCodeInput)
                                }
                            },
                            enabled = inviteCodeInput.length >= 4 && !isBusy,
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(54.dp)
                                .testTag("join_challenge_code_button")
                        ) {
                            if (isBusy) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text("دخول", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                            }
                        }
                    }
                }
            }
        }

        // Live Public Challenges section
        item(key = "public_challenges_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "غرف التحدي العامة المباشرة (${discoverPublicRooms.size})",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = SlateText
                )
            }
        }

        when (publicChallengesState) {
            is UiState.Loading -> {
                item(key = "public_challenges_loading") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = RoyalBlue)
                    }
                }
            }

            is UiState.Error -> {
                item(key = "public_challenges_error") {
                    Card(colors = CardDefaults.cardColors(containerColor = CardWhite)) {
                        Text(
                            text = publicChallengesState.message,
                            color = DangerRed,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }

            is UiState.Success -> {
                if (discoverPublicRooms.isEmpty()) {
                    item(key = "public_challenges_empty") {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = CardWhite)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Campaign,
                                    contentDescription = null,
                                    tint = EmeraldGreen,
                                    modifier = Modifier.size(34.dp)
                                )
                                Text(
                                    text = "لا توجد دعوات تحدي عامة نشطة حالياً",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = SlateText
                                )
                                Text(
                                    text = "ابدأ تحدياً جديداً الآن وأرسل نداءً عاماً لزملائك لحل تمرين معاً!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedSlate
                                )
                            }
                        }
                    }
                } else {
                    items(discoverPublicRooms, key = { "pub_${it.id}" }) { room ->
                        PublicChallengeCard(
                            room = room,
                            onJoinSpeak = { onJoinPublicChallenge(room, true) },
                            onWatchSpectator = { onJoinPublicChallenge(room, false) }
                        )
                    }
                }
            }
        }

        // My Active / Joined Challenge Rooms
        item(key = "my_challenges_header") {
            Text(
                text = "تحدياتي وغرفي (${myRooms.size})",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = SlateText,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        if (myRooms.isEmpty()) {
            item(key = "my_challenges_empty") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = CardWhite)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = null,
                            tint = RoyalBlue
                        )
                        Text(
                            text = "لم تنضم أو تنشئ تحدياً بعد. أنشئ تحدياً واختر صورة الموضوع للمناقشة!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedSlate
                        )
                    }
                }
            }
        } else {
            items(myRooms, key = { "my_${it.id}" }) { room ->
                MyChallengeRoomCard(
                    room = room,
                    isHost = room.hostId == currentUser.uid,
                    onCopyCode = { code ->
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cm.setPrimaryClip(ClipData.newPlainText("MIMO Challenge Code", code))
                        Toast.makeText(context, "تم نسخ رمز الدعوة: $code", Toast.LENGTH_SHORT).show()
                    },
                    onClick = { onOpenChallengeRoom(room.id) }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }

    if (showCreateDialog) {
        CreateChallengeDialog(
            currentUser = currentUser,
            recentPostsWithImages = recentPostsWithImages,
            initialMode = createInitialMode,
            isBusy = isBusy,
            onDismiss = { showCreateDialog = false },
            onCreateChallenge = { title, subject, desc, img, mode, allowSpec ->
                onCreateChallenge(title, subject, desc, img, mode, allowSpec)
                showCreateDialog = false
            }
        )
    }
}

@Composable
private fun PublicChallengeCard(
    room: ChallengeRoom,
    onJoinSpeak: () -> Unit,
    onWatchSpectator: () -> Unit
) {
    val thumbBitmap = rememberAsyncBase64Bitmap(room.topicImageBase64)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, EmeraldGreen.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
            .testTag("public_challenge_card_${room.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                UserAvatar(
                    fullName = room.hostName,
                    isTeacher = room.hostVerifiedTeacher,
                    size = 42.dp,
                    avatarBase64 = room.hostAvatarBase64
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = room.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = SlateText,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${room.hostName} • ${room.subject}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSlate
                    )
                }
                Surface(
                    color = EmeraldGreenContainer,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "مباشر • ${room.totalOnlineParticipants()}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = EmeraldGreen,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            if (thumbBitmap != null) {
                Image(
                    bitmap = thumbBitmap,
                    contentDescription = room.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(125.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
            }

            if (room.activeSpeakerName.isNotBlank()) {
                Surface(
                    color = RoyalBlueContainer,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Mic,
                            contentDescription = null,
                            tint = RoyalBlue,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "${room.activeSpeakerName} يتحدث الآن",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = RoyalBlue
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onJoinSpeak,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1.2f)
                        .heightIn(min = 48.dp)
                        .testTag("join_public_challenge_speak_${room.id}")
                ) {
                    Icon(Icons.Filled.Mic, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("انضمام ومشاركة", maxLines = 1)
                }

                if (room.allowSpectators) {
                    OutlinedButton(
                        onClick = onWatchSpectator,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("watch_public_challenge_${room.id}")
                    ) {
                        Icon(Icons.Filled.Visibility, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("مشاهدة", maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun MyChallengeRoomCard(
    room: ChallengeRoom,
    isHost: Boolean,
    onCopyCode: (String) -> Unit,
    onClick: () -> Unit
) {
    val stopped = room.isStopped()
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("my_challenge_card_${room.id}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            UserAvatar(
                fullName = room.hostName,
                isTeacher = room.hostVerifiedTeacher,
                size = 42.dp,
                avatarBase64 = room.hostAvatarBase64
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = room.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = SlateText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Surface(
                        color = if (stopped) DangerRedContainer else EmeraldGreenContainer,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = if (stopped) "متوقفة" else "نشطة",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (stopped) DangerRed else EmeraldGreen,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = "${room.subject} • ${if (isHost) "أنت صاحب الغرفة" else room.hostName} • ${room.speakerIds.size} متحدث • ${room.viewerIds.size} مشاهد",
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedSlate,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Surface(
                onClick = { onCopyCode(room.inviteCode) },
                color = RoyalBlueContainer,
                shape = RoundedCornerShape(10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = room.inviteCode,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = RoyalBlue
                    )
                    Icon(
                        imageVector = Icons.Filled.ContentCopy,
                        contentDescription = "نسخ الرمز",
                        tint = RoyalBlue,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}
