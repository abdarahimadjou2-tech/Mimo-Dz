package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PersonSearch
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.BorderStroke
import com.example.model.DirectConversation
import com.example.model.PrivateRoom
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.ui.theme.CardWhite
import com.example.ui.theme.DividerGray
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.InputBackground
import com.example.ui.theme.MimoInkBorder
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.ObsidianNavy
import com.example.ui.theme.ReadexProFontFamily
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueContainer
import com.example.ui.theme.SlateText
import com.example.ui.theme.StudioBg
import com.example.ui.theme.UserAvatar
import com.example.ui.theme.VerifiedGold
import com.example.ui.theme.formatTimestampAr

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatInboxScreen(
    currentUser: UserProfile,
    conversationsState: UiState<List<DirectConversation>>,
    rooms: List<PrivateRoom>,
    followedPeers: List<UserProfile>,
    onBack: () -> Unit,
    onOpenGeneralChat: () -> Unit,
    onOpenRoom: (String) -> Unit,
    onOpenDirectConversation: (String) -> Unit,
    onStartChatWithUser: (UserProfile) -> Unit,
    onStartChatByShortId: (String) -> Unit,
    onOpenTeacherGroup: () -> Unit = {},
    mutualFollowerIds: Set<String> = emptySet(),
    peerProfiles: Map<String, UserProfile> = emptyMap()
) {
    var searchQuery by remember { mutableStateOf("") }
    var showNewChatDialog by remember { mutableStateOf(false) }

    val sortedFollowedPeers = remember(followedPeers, mutualFollowerIds) {
        followedPeers.sortedByDescending { it.uid in mutualFollowerIds }
    }

    val loadedConversations = (conversationsState as? UiState.Success)?.data.orEmpty()
    val filteredConversations = remember(loadedConversations, searchQuery, currentUser.uid) {
        if (searchQuery.isBlank()) {
            loadedConversations
        } else {
            val q = searchQuery.trim()
            loadedConversations.filter { conv ->
                val peerUid = conv.participantIds.firstOrNull { it != currentUser.uid }.orEmpty()
                val peerName = conv.participantNames[peerUid].orEmpty()
                peerName.contains(q, ignoreCase = true) || conv.lastMessageText.contains(q, ignoreCase = true)
            }
        }
    }

    val normalizedShortLookup = searchQuery.trim().removePrefix("#").uppercase()
    val showQuickShortLookup = normalizedShortLookup.startsWith("DZ-") && normalizedShortLookup.length >= 5
    val unreadThreadsCount = remember(loadedConversations, currentUser.uid) {
        loadedConversations.count { currentUser.uid in it.unreadBy }
    }

    Scaffold(
        containerColor = StudioBg,
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = currentUser.fullName,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = SlateText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (currentUser.verifiedTeacher) {
                                Icon(
                                    imageVector = Icons.Filled.Verified,
                                    contentDescription = "حساب موثق",
                                    tint = VerifiedGold,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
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
                    actions = {
                        IconButton(
                            onClick = { showNewChatDialog = true },
                            modifier = Modifier.testTag("inbox_new_message_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.EditNote,
                                contentDescription = "محادثة جديدة",
                                tint = RoyalBlue,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = CardWhite)
                )
                HorizontalDivider(color = DividerGray)
            }
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Instagram-style pill search input
            item(key = "inbox_search") {
                Surface(
                    color = CardWhite,
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, MimoInkBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    TextField(
                        value = searchQuery,
                        onValueChange = { if (it.length <= 60) searchQuery = it },
                        placeholder = {
                            Text(
                                text = "بحث أو مراسلة عبر #DZ-XXXX...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedSlate
                            )
                        },
                        leadingIcon = {
                            Icon(Icons.Filled.Search, contentDescription = null, tint = MutedSlate)
                        },
                        singleLine = true,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("inbox_search_input")
                    )
                }
            }

            if (showQuickShortLookup) {
                item(key = "inbox_short_lookup") {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = RoyalBlueContainer)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.PersonSearch, contentDescription = null, tint = RoyalBlue)
                                Text(
                                    text = "بدء مراسلة #$normalizedShortLookup",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = SlateText
                                )
                            }
                            Button(
                                onClick = { onStartChatByShortId(normalizedShortLookup) },
                                modifier = Modifier.testTag("inbox_lookup_dm_button")
                            ) {
                                Text("مراسلة")
                            }
                        }
                    }
                }
            }

            // Story-ring quick contacts & channels strip
            item(key = "inbox_quick_strip") {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item(key = "story_general_chat") {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier
                                .width(72.dp)
                                .clickable(onClick = onOpenGeneralChat)
                                .testTag("inbox_general_chat_ring")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .border(
                                        width = 2.5.dp,
                                        brush = Brush.linearGradient(
                                            listOf(Color(0xFF3797F0), Color(0xFF5B5FEF), EmeraldGreen)
                                        ),
                                        shape = CircleShape
                                    )
                                    .padding(4.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(listOf(RoyalBlue, EmeraldGreen))),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Forum,
                                    contentDescription = "الدردشة العامة",
                                    tint = Color.White,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Text(
                                text = "الشعبة العامة",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = SlateText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    if (currentUser.isTeacherRole) {
                        item(key = "story_teacher_group") {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier
                                    .width(72.dp)
                                    .clickable(onClick = onOpenTeacherGroup)
                                    .testTag("inbox_teacher_group_ring")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .border(
                                            width = 2.5.dp,
                                            brush = Brush.linearGradient(
                                                listOf(VerifiedGold, EmeraldGreen, RoyalBlue)
                                            ),
                                            shape = CircleShape
                                        )
                                        .padding(4.dp)
                                        .clip(CircleShape)
                                        .background(Brush.linearGradient(listOf(EmeraldGreen, Color(0xFF065F46)))),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.MenuBook,
                                        contentDescription = "مجموعة أساتذة المادة",
                                        tint = Color.White,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                                Text(
                                    text = "مجموعة الأساتذة",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = EmeraldGreen,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    items(sortedFollowedPeers, key = { "peer_ring_${it.uid}" }) { peer ->
                        val isMutual = peer.uid in mutualFollowerIds
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier
                                .width(72.dp)
                                .clickable { onStartChatWithUser(peer) }
                                .testTag("inbox_peer_ring_${peer.uid}")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .border(
                                        width = 2.5.dp,
                                        brush = Brush.linearGradient(
                                            when {
                                                peer.verifiedTeacher -> listOf(VerifiedGold, EmeraldGreen, RoyalBlue)
                                                isMutual -> listOf(EmeraldGreen, RoyalBlue)
                                                else -> listOf(Color(0xFF94A3B8), Color(0xFFCBD5E1))
                                            }
                                        ),
                                        shape = CircleShape
                                    )
                                    .padding(4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                UserAvatar(
                                    fullName = peer.fullName,
                                    isTeacher = peer.verifiedTeacher,
                                    size = 54.dp,
                                    avatarBase64 = peer.avatarBase64,
                                    online = peer.isCurrentlyOnline()
                                )
                            }
                            Text(
                                text = peer.firstName.ifBlank { peer.fullName },
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isMutual) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (isMutual) SlateText else MutedSlate,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    items(rooms.take(6), key = { "room_ring_${it.id}" }) { room ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier
                                .width(72.dp)
                                .clickable { onOpenRoom(room.id) }
                                .testTag("inbox_room_ring_${room.id}")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .border(2.dp, EmeraldGreen, CircleShape)
                                    .padding(4.dp)
                                    .clip(CircleShape)
                                    .background(EmeraldGreen.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Groups,
                                    contentDescription = room.title,
                                    tint = EmeraldGreen,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Text(
                                text = room.title,
                                style = MaterialTheme.typography.labelSmall,
                                color = SlateText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            item(key = "inbox_messages_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "الرسائل الخاصة",
                            fontFamily = ReadexProFontFamily,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium,
                            color = ObsidianNavy
                        )
                        if (unreadThreadsCount > 0) {
                            Surface(
                                color = RoyalBlue,
                                shape = CircleShape
                            ) {
                                Text(
                                    text = unreadThreadsCount.toString(),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    TextButton(onClick = { showNewChatDialog = true }) {
                        Text("+ رسالة جديدة", color = RoyalBlue, fontWeight = FontWeight.Bold)
                    }
                }
            }

            when (conversationsState) {
                is UiState.Loading -> {
                    item(key = "inbox_loading") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(36.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = RoyalBlue)
                        }
                    }
                }

                is UiState.Error -> {
                    item(key = "inbox_error") {
                        Text(
                            text = conversationsState.message,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }

                is UiState.Success -> {
                    if (filteredConversations.isEmpty()) {
                        item(key = "inbox_empty") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 28.dp, vertical = 32.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    color = RoyalBlueContainer,
                                    shape = CircleShape,
                                    modifier = Modifier.size(64.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Outlined.ChatBubbleOutline,
                                            contentDescription = null,
                                            tint = RoyalBlue,
                                            modifier = Modifier.size(30.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "لا توجد محادثات خاصة بعد",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = SlateText
                                )
                                Text(
                                    text = "افتح ملف أي زميل أو أستاذ واضغط «مراسلة»، أو ابحث بمعرفه #DZ-XXXX.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MutedSlate,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    } else {
                        items(filteredConversations, key = { it.id }) { conv ->
                            val peerUid = conv.participantIds.firstOrNull { it != currentUser.uid }.orEmpty()
                            val peerProfile = peerProfiles[peerUid]
                            val peerName = peerProfile?.fullName?.takeIf { it.isNotBlank() }
                                ?: conv.participantNames[peerUid].orEmpty().ifBlank { "مستخدم MIMO DZ" }
                            val peerVerified = peerProfile?.verifiedTeacher ?: (conv.participantVerified[peerUid] == true)
                            val isUnread = currentUser.uid in conv.unreadBy

                            Surface(
                                onClick = { onOpenDirectConversation(conv.id) },
                                shape = RoundedCornerShape(18.dp),
                                color = if (isUnread) RoyalBlueContainer.copy(alpha = 0.48f) else CardWhite,
                                border = BorderStroke(
                                    width = if (isUnread) 1.2.dp else 1.dp,
                                    color = if (isUnread) RoyalBlue.copy(alpha = 0.35f) else MimoInkBorder
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 2.dp)
                                    .testTag("dm_thread_${conv.id}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(modifier = Modifier.size(52.dp)) {
                                        UserAvatar(
                                            fullName = peerName,
                                            isTeacher = peerVerified,
                                            size = 52.dp,
                                            avatarBase64 = peerProfile?.avatarBase64.orEmpty(),
                                            online = peerProfile?.isCurrentlyOnline() == true
                                        )
                                    }

                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = peerName,
                                                fontFamily = ReadexProFontFamily,
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    fontWeight = if (isUnread) FontWeight.ExtraBold else FontWeight.SemiBold
                                                ),
                                                color = SlateText,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (peerVerified) {
                                                Icon(
                                                    imageVector = Icons.Filled.Verified,
                                                    contentDescription = null,
                                                    tint = VerifiedGold,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                        }

                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = conv.lastMessageText.ifBlank { "ابدأ المحادثة الآن..." },
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    fontWeight = if (isUnread) FontWeight.Bold else FontWeight.Normal
                                                ),
                                                color = if (isUnread) SlateText else MutedSlate,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f, fill = false)
                                            )
                                            Text(
                                                text = "• ${formatTimestampAr(conv.lastMessageAt)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MutedSlate
                                            )
                                        }
                                    }

                                    if (isUnread) {
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .clip(CircleShape)
                                                .background(RoyalBlue)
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

    if (showNewChatDialog) {
        var shortIdInput by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showNewChatDialog = false },
            title = { Text("محادثة خاصة جديدة", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "أدخل معرف الطالب أو الأستاذ (#DZ-XXXX) لبدء مراسلته مباشرة.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSlate
                    )
                    OutlinedTextField(
                        value = shortIdInput,
                        onValueChange = { if (it.length <= 16) shortIdInput = it },
                        label = { Text("المعرف (#DZ-XXXX)") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("new_dm_short_id_input")
                    )
                    if (sortedFollowedPeers.isNotEmpty()) {
                        Text(
                            text = "أو اختر من تتابعهم:",
                            style = MaterialTheme.typography.labelMedium,
                            color = SlateText
                        )
                        sortedFollowedPeers.take(6).forEach { peer ->
                            val isMutual = peer.uid in mutualFollowerIds
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        showNewChatDialog = false
                                        onStartChatWithUser(peer)
                                    }
                                    .padding(vertical = 6.dp, horizontal = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                UserAvatar(
                                    fullName = peer.fullName,
                                    isTeacher = peer.verifiedTeacher,
                                    size = 34.dp,
                                    avatarBase64 = peer.avatarBase64,
                                    online = peer.isCurrentlyOnline()
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = peer.fullName,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = SlateText
                                    )
                                    Text(
                                        text = if (isMutual) "متابعة متبادلة • متاح للمراسلة" else "بانتظار متابعته لك",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isMutual) EmeraldGreen else MutedSlate
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (shortIdInput.isNotBlank()) {
                            showNewChatDialog = false
                            onStartChatByShortId(shortIdInput)
                        }
                    },
                    enabled = shortIdInput.isNotBlank(),
                    modifier = Modifier.testTag("confirm_new_dm_button")
                ) {
                    Text("مراسلة")
                }
            },
            dismissButton = {
                TextButton(onClick = { showNewChatDialog = false }) {
                    Text("إلغاء")
                }
            }
        )
    }
}
