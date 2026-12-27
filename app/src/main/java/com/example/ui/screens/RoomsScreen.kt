package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Public
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AlgerianData
import com.example.model.PrivateRoom
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DividerGray
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldGreenContainer
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueContainer
import com.example.ui.theme.SlateText
import com.example.ui.theme.SurfaceBackground
import com.example.ui.theme.VerifiedGold
import com.example.ui.theme.VerifiedGoldContainer

import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import com.example.model.ChallengeRoom
import com.example.model.ChallengeRoomMode
import com.example.model.Post

@Composable
fun RoomsScreen(
    currentUser: UserProfile,
    roomsState: UiState<List<PrivateRoom>>,
    publicRoomsState: UiState<List<PrivateRoom>> = UiState.Success(emptyList()),
    onOpenRoom: (String) -> Unit,
    onOpenGeneralChat: () -> Unit,
    onCreateRoom: (title: String, subject: String, description: String, publicRoom: Boolean, broadcastOnly: Boolean) -> Unit,
    onJoinPublicRoom: (PrivateRoom) -> Unit = {},
    onOpenTeacherGroup: () -> Unit = {},
    selectedSectionIndex: Int = 0,
    onSelectSectionIndex: (Int) -> Unit = {},
    myChallengesState: UiState<List<ChallengeRoom>> = UiState.Success(emptyList()),
    publicChallengesState: UiState<List<ChallengeRoom>> = UiState.Success(emptyList()),
    recentPostsWithImages: List<Post> = emptyList(),
    challengeBusy: Boolean = false,
    onCreateChallenge: (String, String, String, String, ChallengeRoomMode, Boolean, String, Long) -> Unit = { _, _, _, _, _, _, _, _ -> },
    onJoinChallengeByCode: (String) -> Unit = {},
    onOpenChallengeRoom: (String) -> Unit = {},
    onJoinPublicChallenge: (ChallengeRoom, Boolean) -> Unit = { _, _ -> }
) {
    var showCreateDialog by remember { mutableStateOf(false) }

    val discoverablePublicRooms = remember(publicRoomsState, currentUser.uid) {
        (publicRoomsState as? UiState.Success)?.data
            ?.filter { it.publicRoom && currentUser.uid !in it.memberIds }
            .orEmpty()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
    ) {
        val sectionTitles = listOf("ساحة المنافسة", "مجموعات الأساتذة")
        val activeSection = selectedSectionIndex.coerceIn(0, 1)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            shape = RoundedCornerShape(16.dp),
            color = CardWhite,
            border = BorderStroke(1.dp, com.example.ui.theme.MimoInkBorder),
            shadowElevation = 1.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                sectionTitles.forEachIndexed { idx, label ->
                    val isSelected = activeSection == idx
                    Surface(
                        onClick = { onSelectSectionIndex(idx) },
                        shape = RoundedCornerShape(12.dp),
                        color = when {
                            isSelected && idx == 0 -> com.example.ui.theme.ObsidianNavy
                            isSelected -> RoyalBlue
                            else -> Color.Transparent
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("rooms_section_tab_$idx")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = if (idx == 0) Icons.Filled.Campaign else Icons.Filled.Groups,
                                contentDescription = null,
                                tint = when {
                                    isSelected && idx == 0 -> com.example.ui.theme.AmberGold
                                    isSelected -> Color.White
                                    else -> MutedSlate
                                },
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = label,
                                fontFamily = com.example.ui.theme.ReadexProFontFamily,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isSelected) Color.White else MutedSlate,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        if (activeSection == 0) {
            ChallengesHubScreen(
                currentUser = currentUser,
                myChallengesState = myChallengesState,
                publicChallengesState = publicChallengesState,
                recentPostsWithImages = recentPostsWithImages,
                isBusy = challengeBusy,
                onCreateChallenge = onCreateChallenge,
                onJoinByCode = onJoinChallengeByCode,
                onOpenChallengeRoom = onOpenChallengeRoom,
                onJoinPublicChallenge = onJoinPublicChallenge
            )
            return@Column
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Quick access to General Cohort Chat
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenGeneralChat)
                        .testTag("rooms_open_general_chat"),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, com.example.ui.theme.MimoInkBorder),
                    colors = CardDefaults.cardColors(containerColor = RoyalBlueContainer)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                color = RoyalBlue,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Forum,
                                    contentDescription = "الدردشة العامة",
                                    tint = Color.White,
                                    modifier = Modifier
                                        .padding(8.dp)
                                        .size(22.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "الدردشة العامة للشعبة / السنة",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = RoyalBlue
                                )
                                Text(
                                    text = AlgerianData.cohortLabel(currentUser.cohortKey),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SlateText
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = null,
                            tint = RoyalBlue
                        )
                    }
                }
            }

            if (currentUser.isTeacherRole) {
                item {
                    val teacherCycle = if (currentUser.cycle == "متوسط") "متوسط" else "ثانوي"
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onOpenTeacherGroup)
                            .testTag("rooms_open_teacher_group"),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, com.example.ui.theme.MimoInkBorder),
                        colors = CardDefaults.cardColors(containerColor = EmeraldGreenContainer)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    color = EmeraldGreen,
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.MenuBook,
                                        contentDescription = "مجموعة أساتذة المادة والمستوى",
                                        tint = Color.White,
                                        modifier = Modifier
                                            .padding(8.dp)
                                            .size(22.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "مجموعة أساتذة المادة والمستوى",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = EmeraldGreen
                                    )
                                    Text(
                                        text = AlgerianData.teacherGroupLabel(currentUser.subject, teacherCycle),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = SlateText
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = null,
                                tint = EmeraldGreen
                            )
                        }
                    }
                }

                item {
                    Button(
                        onClick = { showCreateDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("create_room_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen)
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "+ إنشاء مجموعة جديدة (عامة أو خاصة)",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }

            item {
                Text(
                    text = "مجموعاتي وغرفي",
                    style = MaterialTheme.typography.titleLarge,
                    color = SlateText,
                    modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
                )
            }

            when (roomsState) {
                is UiState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = RoyalBlue)
                        }
                    }
                }

                is UiState.Error -> {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = CardWhite)
                        ) {
                            Text(
                                text = roomsState.message,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                }

                is UiState.Success -> {
                    if (roomsState.data.isEmpty()) {
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = CardWhite)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Groups,
                                        contentDescription = null,
                                        tint = EmeraldGreen,
                                        modifier = Modifier.size(44.dp)
                                    )
                                    Text(
                                        text = if (currentUser.isTeacherRole) {
                                            "لم تقم بإنشاء أي مجموعة بعد"
                                        } else {
                                            "لم تنضم لأي مجموعة أستاذ بعد"
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        color = SlateText
                                    )
                                    Text(
                                        text = if (currentUser.isTeacherRole) {
                                            "أنشئ مجموعة عامة لتظهر للتلاميذ في البحث، أو غرفة خاصة بالدعوة عبر المعرف."
                                        } else {
                                            "يمكنك الانضمام إلى المجموعات العامة بالأسفل أو عبر البحث، أو مشاركة معرفك (${currentUser.shortId}) مع أستاذك."
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MutedSlate
                                    )
                                }
                            }
                        }
                    } else {
                        items(roomsState.data, key = { it.id }) { room ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenRoom(room.id) }
                                    .testTag("room_card_${room.id}"),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = CardWhite),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Surface(
                                            color = if (room.publicRoom) RoyalBlueContainer else EmeraldGreenContainer,
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (room.publicRoom) Icons.Filled.Public else Icons.Filled.Lock,
                                                contentDescription = null,
                                                tint = if (room.publicRoom) RoyalBlue else EmeraldGreen,
                                                modifier = Modifier
                                                    .padding(10.dp)
                                                    .size(24.dp)
                                            )
                                        }
                                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = room.title,
                                                    style = MaterialTheme.typography.titleMedium.copy(
                                                        fontWeight = FontWeight.Bold
                                                    ),
                                                    color = SlateText,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f, fill = false)
                                                )
                                                Surface(
                                                    shape = RoundedCornerShape(6.dp),
                                                    color = if (room.publicRoom) RoyalBlueContainer else EmeraldGreenContainer
                                                ) {
                                                    Text(
                                                        text = if (room.publicRoom) "عامة" else "خاصة",
                                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                        color = if (room.publicRoom) RoyalBlue else EmeraldGreen,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                                if (room.broadcastOnly) {
                                                    Surface(
                                                        shape = RoundedCornerShape(6.dp),
                                                        color = VerifiedGoldContainer
                                                    ) {
                                                        Text(
                                                            text = "قناة بث",
                                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                            color = Color(0xFF92400E),
                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                        )
                                                    }
                                                }
                                            }
                                            Text(
                                                text = "${room.subject} • الأستاذ ${room.teacherName}",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MutedSlate
                                            )
                                            Text(
                                                text = "${room.memberIds.size} أعضاء",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = EmeraldGreen
                                            )
                                        }
                                    }
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                        contentDescription = "فتح المجموعة",
                                        tint = MutedSlate
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (discoverablePublicRooms.isNotEmpty()) {
                item(key = "discover_public_rooms_header") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp, bottom = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Public,
                            contentDescription = null,
                            tint = RoyalBlue,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "مجموعات الأساتذة العامة",
                            style = MaterialTheme.typography.titleLarge,
                            color = SlateText
                        )
                    }
                }

                items(discoverablePublicRooms, key = { "public_${it.id}" }) { room ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenRoom(room.id) }
                            .testTag("public_room_card_${room.id}"),
                        shape = RoundedCornerShape(12.dp),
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
                            Surface(
                                color = RoyalBlueContainer,
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Public,
                                    contentDescription = null,
                                    tint = RoyalBlue,
                                    modifier = Modifier
                                        .padding(10.dp)
                                        .size(24.dp)
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = room.title,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = SlateText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    if (room.broadcastOnly) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = VerifiedGoldContainer
                                        ) {
                                            Text(
                                                text = "قناة بث",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = Color(0xFF92400E),
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = "${room.subject} • الأستاذ ${room.teacherName} • ${room.memberIds.size} أعضاء",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedSlate
                                )
                                if (room.description.isNotBlank()) {
                                    Text(
                                        text = room.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SlateText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Button(
                                onClick = { onJoinPublicRoom(room) },
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                                modifier = Modifier.testTag("join_public_room_${room.id}")
                            ) {
                                Text(
                                    text = "انضمام",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        var title by remember { mutableStateOf("") }
        var subject by remember {
            mutableStateOf(currentUser.subject.ifBlank { AlgerianData.subjects.first() })
        }
        var description by remember { mutableStateOf("") }
        var isPublicRoom by remember { mutableStateOf(true) }
        var isBroadcastOnly by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("إنشاء مجموعة أو قناة أستاذ", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { if (it.length <= 100) title = it },
                        label = { Text("عنوان المجموعة (مثال: فوج البكالوريا)") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("room_title_input")
                    )
                    if (currentUser.subject.isNotBlank()) {
                        OutlinedTextField(
                            value = currentUser.subject,
                            onValueChange = {},
                            readOnly = true,
                            enabled = false,
                            label = { Text("المادة (مخصصة لحسابك)") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("room_locked_subject_badge")
                        )
                    } else {
                        SelectorDropdown(
                            label = "المادة",
                            selectedText = subject,
                            options = AlgerianData.subjects,
                            onOptionSelected = { idx -> subject = AlgerianData.subjects[idx] },
                            testTag = "room_subject_dropdown"
                        )
                    }

                    Text(
                        text = "نوع المجموعة:",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = SlateText
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            onClick = { isPublicRoom = true },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isPublicRoom) RoyalBlueContainer else CardWhite,
                            border = BorderStroke(
                                1.5.dp,
                                if (isPublicRoom) RoyalBlue else DividerGray
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("room_visibility_public")
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Public,
                                        contentDescription = null,
                                        tint = if (isPublicRoom) RoyalBlue else MutedSlate,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "عامة",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (isPublicRoom) RoyalBlue else SlateText
                                    )
                                }
                                Text(
                                    text = "تظهر للتلاميذ في البحث ويمكنهم الانضمام مباشرة",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MutedSlate
                                )
                            }
                        }
                        Surface(
                            onClick = { isPublicRoom = false },
                            shape = RoundedCornerShape(12.dp),
                            color = if (!isPublicRoom) EmeraldGreenContainer else CardWhite,
                            border = BorderStroke(
                                1.5.dp,
                                if (!isPublicRoom) EmeraldGreen else DividerGray
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("room_visibility_private")
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Lock,
                                        contentDescription = null,
                                        tint = if (!isPublicRoom) EmeraldGreen else MutedSlate,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "خاصة",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (!isPublicRoom) EmeraldGreen else SlateText
                                    )
                                }
                                Text(
                                    text = "مخفية من البحث وتتم الإضافة عبر المعرف #DZ",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MutedSlate
                                )
                            }
                        }
                    }

                    Text(
                        text = "نمط النشر والتفاعل:",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = SlateText
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            onClick = { isBroadcastOnly = false },
                            shape = RoundedCornerShape(12.dp),
                            color = if (!isBroadcastOnly) EmeraldGreenContainer else CardWhite,
                            border = BorderStroke(
                                1.5.dp,
                                if (!isBroadcastOnly) EmeraldGreen else DividerGray
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("room_mode_chat")
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Forum,
                                        contentDescription = null,
                                        tint = if (!isBroadcastOnly) EmeraldGreen else MutedSlate,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "مجموعة دردشة",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (!isBroadcastOnly) EmeraldGreen else SlateText
                                    )
                                }
                                Text(
                                    text = "يتواصل التلاميذ والأستاذ بحرية",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MutedSlate
                                )
                            }
                        }
                        Surface(
                            onClick = { isBroadcastOnly = true },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isBroadcastOnly) VerifiedGoldContainer else CardWhite,
                            border = BorderStroke(
                                1.5.dp,
                                if (isBroadcastOnly) VerifiedGold else DividerGray
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("room_mode_broadcast")
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Campaign,
                                        contentDescription = null,
                                        tint = if (isBroadcastOnly) VerifiedGold else MutedSlate,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "قناة بث",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (isBroadcastOnly) Color(0xFF92400E) else SlateText
                                    )
                                }
                                Text(
                                    text = "المالك فقط ينشر الدروس والتنبيهات",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MutedSlate
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = description,
                        onValueChange = { if (it.length <= 300) description = it },
                        label = { Text("وصف مختصر (اختياري)") },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.trim().length >= 2) {
                            onCreateRoom(title, subject, description, isPublicRoom, isBroadcastOnly)
                            showCreateDialog = false
                        }
                    },
                    enabled = title.trim().length >= 2,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
                    modifier = Modifier.testTag("confirm_create_room_button")
                ) {
                    Text(
                        when {
                            isPublicRoom && isBroadcastOnly -> "إنشاء قناة عامة"
                            isPublicRoom -> "إنشاء مجموعة عامة"
                            isBroadcastOnly -> "إنشاء قناة خاصة"
                            else -> "إنشاء غرفة خاصة"
                        }
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) {
                    Text("إلغاء")
                }
            }
        )
    }
}

