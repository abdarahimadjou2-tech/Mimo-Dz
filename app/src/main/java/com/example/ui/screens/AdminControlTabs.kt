package com.example.ui.screens

import android.graphics.Bitmap
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.AdPlacement
import com.example.model.AdSettings
import com.example.model.AlgerianData
import com.example.model.Announcement
import com.example.model.AnnouncementPriority
import com.example.model.Post
import com.example.model.PrivateRoom
import com.example.model.SponsoredAd
import com.example.model.TargetAudience
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.ui.components.FullscreenImageViewerDialog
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
import com.example.ui.theme.VerifiedGold
import com.example.ui.theme.VerifiedGoldContainer
import com.example.ui.theme.formatTimestampAr
import com.example.util.encodeCompressedImage
import com.example.util.rememberAsyncBase64Bitmap
import kotlinx.coroutines.launch

@Composable
fun AdminControlUsersPostsRoomsTab(
    currentUid: String,
    usersState: UiState<List<UserProfile>>,
    postsState: UiState<List<Post>>,
    roomsState: UiState<List<PrivateRoom>>,
    onSuspendUser: (String, Boolean) -> Unit,
    onVerifyTeacher: (String, Boolean) -> Unit,
    onDeleteUser: (UserProfile) -> Unit,
    onDeletePost: (String) -> Unit,
    onDeleteRoom: (String) -> Unit
) {
    var subTab by remember { mutableIntStateOf(0) } // 0: Users, 1: Posts, 2: Rooms
    var search by remember { mutableStateOf("") }
    var pendingDeleteUser by remember { mutableStateOf<UserProfile?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = CardWhite)
        ) {
            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val sections = listOf("المستخدمون", "المنشورات", "الغرف الخاصة")
                    items(sections.size) { idx ->
                        FilterChip(
                            selected = subTab == idx,
                            onClick = { subTab = idx },
                            label = { Text(sections[idx]) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RoyalBlue,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.testTag("admin_control_subtab_$idx")
                        )
                    }
                }
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text("بحث بالاسم، المعرف #DZ-، الولاية، أو المحتوى...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        when (subTab) {
            0 -> {
                when (usersState) {
                    is UiState.Loading -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                        CircularProgressIndicator(color = RoyalBlue)
                    }
                    is UiState.Error -> Text(usersState.message, color = DangerRed, modifier = Modifier.padding(16.dp))
                    is UiState.Success -> {
                        val q = search.trim().removePrefix("#")
                        val filtered = if (q.isBlank()) usersState.data else usersState.data.filter {
                            it.fullName.contains(q, true) ||
                                it.shortId.contains(q, true) ||
                                it.wilayaName.contains(q, true) ||
                                it.subject.contains(q, true)
                        }
                        LazyColumn(
                            contentPadding = PaddingValues(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(filtered, key = { it.uid }) { user ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = CardWhite)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Text(
                                                        text = user.fullName,
                                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                                        color = SlateText
                                                    )
                                                    if (user.verifiedTeacher) {
                                                        Icon(Icons.Filled.Verified, null, tint = VerifiedGold, modifier = Modifier.size(16.dp))
                                                    }
                                                }
                                                Text(
                                                    text = "#${user.shortId} • ${user.subtitleLabel}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MutedSlate
                                                )
                                            }
                                            Surface(
                                                color = if (user.suspended) DangerRedContainer else EmeraldGreenContainer,
                                                shape = RoundedCornerShape(12.dp)
                                            ) {
                                                Text(
                                                    text = if (user.suspended) "معلّق" else if (user.isTeacherRole) "أستاذ" else "تلميذ",
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = if (user.suspended) DangerRed else EmeraldGreen,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                        }

                                        if (user.uid != currentUid) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                if (user.isTeacherRole) {
                                                    OutlinedButton(
                                                        onClick = { onVerifyTeacher(user.uid, !user.verifiedTeacher) },
                                                        modifier = Modifier.weight(1f),
                                                        shape = RoundedCornerShape(8.dp)
                                                    ) {
                                                        Text(
                                                            text = if (user.verifiedTeacher) "إلغاء التوثيق" else "توثيق الأستاذ",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = VerifiedGold
                                                        )
                                                    }
                                                }
                                                OutlinedButton(
                                                    onClick = { onSuspendUser(user.uid, !user.suspended) },
                                                    modifier = Modifier.weight(1f),
                                                    shape = RoundedCornerShape(8.dp)
                                                ) {
                                                    Text(
                                                        text = if (user.suspended) "تفعيل الحساب" else "تعليق الحساب",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = if (user.suspended) EmeraldGreen else DangerRed
                                                    )
                                                }
                                                OutlinedButton(
                                                    onClick = { pendingDeleteUser = user },
                                                    shape = RoundedCornerShape(8.dp)
                                                ) {
                                                    Icon(Icons.Filled.DeleteForever, contentDescription = "حذف الحساب", tint = DangerRed, modifier = Modifier.size(16.dp))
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

            1 -> {
                when (postsState) {
                    is UiState.Loading -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                        CircularProgressIndicator(color = RoyalBlue)
                    }
                    is UiState.Error -> Text(postsState.message, color = DangerRed, modifier = Modifier.padding(16.dp))
                    is UiState.Success -> {
                        var previewPostImage by remember { mutableStateOf<Pair<String, String>?>(null) }
                        val q = search.trim()
                        val filtered = if (q.isBlank()) postsState.data else postsState.data.filter {
                            it.authorName.contains(q, true) ||
                                it.title.contains(q, true) ||
                                it.content.contains(q, true) ||
                                it.subjectTag.contains(q, true)
                        }
                        LazyColumn(
                            contentPadding = PaddingValues(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(filtered, key = { it.id }) { post ->
                                val postBmp = rememberAsyncBase64Bitmap(post.imageBase64)
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = CardWhite)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "${post.authorName} • ${post.subjectTag} • ${AlgerianData.cohortLabel(post.cohortKey)}",
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                color = RoyalBlue,
                                                modifier = Modifier.weight(1f),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = formatTimestampAr(post.createdAt),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MutedSlate
                                            )
                                        }
                                        if (post.title.isNotBlank()) {
                                            Text(post.title, style = MaterialTheme.typography.titleSmall, color = SlateText)
                                        }
                                        Text(
                                            text = post.content,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MutedSlate,
                                            maxLines = 3,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (postBmp != null) {
                                            Image(
                                                bitmap = postBmp,
                                                contentDescription = "صورة المنشور",
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .heightIn(min = 100.dp, max = 180.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .clickable { previewPostImage = post.imageBase64 to post.authorName }
                                            )
                                        }
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "❤ ${post.likesCount} • 💬 ${post.commentsCount}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MutedSlate
                                            )
                                            Button(
                                                onClick = { onDeletePost(post.id) },
                                                colors = ButtonDefaults.buttonColors(containerColor = DangerRed),
                                                shape = RoundedCornerShape(8.dp)
                                            ) {
                                                Icon(Icons.Filled.DeleteForever, null, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("حذف المنشور", style = MaterialTheme.typography.labelSmall)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        previewPostImage?.let { (base64, author) ->
                            FullscreenImageViewerDialog(
                                imageBase64 = base64,
                                title = "صورة منشور — $author",
                                onDismiss = { previewPostImage = null }
                            )
                        }
                    }
                }
            }

            else -> {
                when (roomsState) {
                    is UiState.Loading -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                        CircularProgressIndicator(color = RoyalBlue)
                    }
                    is UiState.Error -> Text(roomsState.message, color = DangerRed, modifier = Modifier.padding(16.dp))
                    is UiState.Success -> {
                        val q = search.trim()
                        val filtered = if (q.isBlank()) roomsState.data else roomsState.data.filter {
                            it.title.contains(q, true) ||
                                it.teacherName.contains(q, true) ||
                                it.subject.contains(q, true)
                        }
                        LazyColumn(
                            contentPadding = PaddingValues(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(filtered, key = { it.id }) { room ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = CardWhite)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(Icons.Filled.Groups, null, tint = RoyalBlue, modifier = Modifier.size(28.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = room.title,
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = SlateText
                                            )
                                            Text(
                                                text = "الأستاذ: ${room.teacherName} • ${room.subject} • ${room.memberIds.size} أعضاء",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MutedSlate
                                            )
                                        }
                                        OutlinedButton(
                                            onClick = { onDeleteRoom(room.id) },
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Icon(Icons.Filled.DeleteForever, contentDescription = "حذف الغرفة", tint = DangerRed, modifier = Modifier.size(16.dp))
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

    pendingDeleteUser?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDeleteUser = null },
            title = { Text("تأكيد حذف الحساب") },
            text = { Text("هل أنت متأكد من حذف حساب ${target.fullName} (#${target.shortId}) نهائياً؟") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteUser(target)
                        pendingDeleteUser = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
                ) {
                    Text("حذف نهائي")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteUser = null }) {
                    Text("إلغاء")
                }
            }
        )
    }
}

@Composable
fun AdminAnnouncementsTab(
    senderName: String,
    announcementsState: UiState<List<Announcement>>,
    isSubmitting: Boolean,
    onSendAnnouncement: (
        senderName: String,
        title: String,
        message: String,
        priority: AnnouncementPriority,
        targetAudience: TargetAudience,
        targetWilayaCode: Int,
        targetCohortKey: String,
        onSuccess: () -> Unit
    ) -> Unit,
    onDeleteAnnouncement: (String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf(AnnouncementPriority.IMPORTANT) }
    var audience by remember { mutableStateOf(TargetAudience.ALL) }
    var selectedWilayaCode by remember { mutableIntStateOf(0) } // 0 = All 58 Wilayas
    var selectedCohortKey by remember { mutableStateOf("ALL") }

    val wilayaOptions = remember {
        listOf("كل الولايات (58 ولاية)") + AlgerianData.wilayas.map { it.displayName }
    }
    val cohortOptions = remember {
        listOf("ALL" to "جميع التلاميذ / كل الشعب") + AlgerianData.allChatCohorts.map { it.id to it.labelAr }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.NotificationsActive, null, tint = RoyalBlue)
                        Text(
                            text = "إرسال إشعار فوري للتلاميذ والأساتذة",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = SlateText
                        )
                    }

                    OutlinedTextField(
                        value = title,
                        onValueChange = { if (it.length <= 120) title = it },
                        label = { Text("عنوان الإشعار") },
                        placeholder = { Text("مثال: تذكير هام بموعد المراجعة الوطنية") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_announcement_title_input")
                    )

                    OutlinedTextField(
                        value = message,
                        onValueChange = { if (it.length <= 1000) message = it },
                        label = { Text("نص الإشعار") },
                        minLines = 3,
                        maxLines = 5,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_announcement_message_input")
                    )

                    Text("أهمية الإشعار:", style = MaterialTheme.typography.labelLarge, color = SlateText)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(AnnouncementPriority.entries) { p ->
                            FilterChip(
                                selected = priority == p,
                                onClick = { priority = p },
                                label = { Text(p.labelAr) }
                            )
                        }
                    }

                    Text("الفئة المستهدفة:", style = MaterialTheme.typography.labelLarge, color = SlateText)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(TargetAudience.entries) { a ->
                            FilterChip(
                                selected = audience == a,
                                onClick = { audience = a },
                                label = { Text(a.labelAr) }
                            )
                        }
                    }

                    SelectorDropdown(
                        label = "الولاية المستهدفة",
                        selectedText = if (selectedWilayaCode == 0) {
                            wilayaOptions.first()
                        } else {
                            AlgerianData.wilayas.firstOrNull { it.code == selectedWilayaCode }?.displayName
                                ?: wilayaOptions.first()
                        },
                        options = wilayaOptions,
                        onOptionSelected = { idx ->
                            selectedWilayaCode = if (idx == 0) 0 else AlgerianData.wilayas[idx - 1].code
                        },
                        testTag = "admin_announcement_wilaya_dropdown"
                    )

                    SelectorDropdown(
                        label = "السنة / الشعبة المستهدفة",
                        selectedText = cohortOptions.firstOrNull { it.first == selectedCohortKey }?.second
                            ?: cohortOptions.first().second,
                        options = cohortOptions.map { it.second },
                        onOptionSelected = { idx ->
                            selectedCohortKey = cohortOptions[idx].first
                        },
                        testTag = "admin_announcement_cohort_dropdown"
                    )

                    Button(
                        onClick = {
                            onSendAnnouncement(
                                senderName,
                                title,
                                message,
                                priority,
                                audience,
                                selectedWilayaCode,
                                selectedCohortKey
                            ) {
                                title = ""
                                message = ""
                            }
                        },
                        enabled = title.isNotBlank() && message.isNotBlank() && !isSubmitting,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("admin_send_announcement_button"),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
                    ) {
                        if (isSubmitting) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Filled.NotificationsActive, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("إرسال الإشعار الآن", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "سجل الإشعارات المرسلة",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = SlateText,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }

        when (announcementsState) {
            is UiState.Loading -> item {
                Box(Modifier.fillMaxWidth().padding(24.dp), Alignment.Center) {
                    CircularProgressIndicator(color = RoyalBlue)
                }
            }
            is UiState.Error -> item {
                Text(announcementsState.message, color = DangerRed)
            }
            is UiState.Success -> {
                if (announcementsState.data.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = CardWhite)
                        ) {
                            Text(
                                text = "لم يتم إرسال إشعارات جماعية بعد.",
                                color = MutedSlate,
                                modifier = Modifier.padding(20.dp)
                            )
                        }
                    }
                } else {
                    items(announcementsState.data, key = { it.id }) { ann ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = CardWhite)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(ann.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = SlateText)
                                    Text(ann.message, style = MaterialTheme.typography.bodySmall, color = MutedSlate)
                                    val wilayaText = if (ann.targetWilayaCode == 0L) "كل الولايات" else "ولاية ${ann.targetWilayaCode}"
                                    val cohortText = if (ann.targetCohortKey == "ALL") "كل الشعب" else AlgerianData.cohortLabel(ann.targetCohortKey)
                                    Text(
                                        text = "${TargetAudience.entries.firstOrNull { it.name == ann.targetAudience }?.labelAr ?: ann.targetAudience} • $wilayaText • $cohortText",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = RoyalBlue
                                    )
                                }
                                IconButton(onClick = { onDeleteAnnouncement(ann.id) }) {
                                    Icon(Icons.Filled.DeleteForever, contentDescription = "حذف الإشعار", tint = DangerRed)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminSponsoredAdsTab(
    adsState: UiState<List<SponsoredAd>>,
    adSettings: AdSettings = AdSettings(),
    isSubmitting: Boolean,
    onCreateAd: (
        title: String,
        description: String,
        advertiserName: String,
        ctaText: String,
        targetUrl: String,
        imageBase64: String,
        placement: AdPlacement,
        targetAudience: TargetAudience,
        targetWilayaCode: Int,
        targetCohortKey: String,
        onSuccess: () -> Unit
    ) -> Unit,
    onToggleAdActive: (String, Boolean) -> Unit,
    onDeleteAd: (String) -> Unit,
    onSaveAdSettings: (AdSettings) -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Ad frequency, Interstitial & Google AdMob settings state
    var interstitialEnabled by remember(adSettings) { mutableStateOf(adSettings.interstitialEnabled) }
    var showOnAppOpen by remember(adSettings) { mutableStateOf(adSettings.showOnAppOpen) }
    var cooldownSeconds by remember(adSettings) { mutableLongStateOf(adSettings.interstitialCooldownSeconds) }
    var everyActions by remember(adSettings) { mutableLongStateOf(adSettings.interstitialEveryActions) }
    var bannerRotateSeconds by remember(adSettings) { mutableLongStateOf(adSettings.bannerRotateSeconds) }
    var feedAdInterval by remember(adSettings) { mutableLongStateOf(adSettings.feedAdInterval) }
    var admobEnabled by remember(adSettings) { mutableStateOf(adSettings.admobEnabled) }
    var admobBannerEnabled by remember(adSettings) { mutableStateOf(adSettings.admobBannerEnabled) }
    var admobInterstitialEnabled by remember(adSettings) { mutableStateOf(adSettings.admobInterstitialEnabled) }
    var admobBannerUnitId by remember(adSettings) { mutableStateOf(adSettings.admobBannerUnitId) }
    var admobInterstitialUnitId by remember(adSettings) { mutableStateOf(adSettings.admobInterstitialUnitId) }

    LaunchedEffect(adSettings) {
        interstitialEnabled = adSettings.interstitialEnabled
        showOnAppOpen = adSettings.showOnAppOpen
        cooldownSeconds = adSettings.interstitialCooldownSeconds
        everyActions = adSettings.interstitialEveryActions
        bannerRotateSeconds = adSettings.bannerRotateSeconds
        feedAdInterval = adSettings.feedAdInterval
        admobEnabled = adSettings.admobEnabled
        admobBannerEnabled = adSettings.admobBannerEnabled
        admobInterstitialEnabled = adSettings.admobInterstitialEnabled
        admobBannerUnitId = adSettings.admobBannerUnitId
        admobInterstitialUnitId = adSettings.admobInterstitialUnitId
    }

    // Create Ad form state
    var title by remember { mutableStateOf("") }
    var advertiserName by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var includeExternalLink by remember { mutableStateOf(false) }
    var ctaText by remember { mutableStateOf("زيارة الموقع") }
    var targetUrl by remember { mutableStateOf("") }
    var placement by remember { mutableStateOf(AdPlacement.ALL) }
    var audience by remember { mutableStateOf(TargetAudience.ALL) }
    var selectedWilayaCode by remember { mutableIntStateOf(0) }
    var selectedCohortKey by remember { mutableStateOf("ALL") }
    var imageBase64 by remember { mutableStateOf("") }
    var imageBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isEncodingImage by remember { mutableStateOf(false) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            isEncodingImage = true
            scope.launch {
                val encoded = encodeCompressedImage(context, uri, maxDimension = 720)
                isEncodingImage = false
                if (encoded != null) {
                    imageBase64 = encoded.first
                    imageBitmap = encoded.second
                    Toast.makeText(context, "تم تحديد صورة الإعلان بنجاح", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "تعذر قراءة الصورة، جرب صورة أخرى", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val wilayaOptions = remember {
        listOf("كل الولايات (58 ولاية)") + AlgerianData.wilayas.map { it.displayName }
    }
    val cohortOptions = remember {
        listOf("ALL" to "كل التلاميذ / كل الشعب") + AlgerianData.allChatCohorts.map { it.id to it.labelAr }
    }
    val placementOptions = remember {
        listOf(
            AdPlacement.ALL,
            AdPlacement.INTERSTITIAL,
            AdPlacement.FEED_NATIVE,
            AdPlacement.BOTTOM_BANNER
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // 1. Interstitial & Ad Display Rotation Settings Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, RoyalBlue.copy(alpha = 0.25f), RoundedCornerShape(14.dp)),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.Tune, null, tint = RoyalBlue)
                        Text(
                            text = "إعدادات عرض الإعلانات والإعلان البيني",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = SlateText
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("تفعيل الإعلان البيني (ملء الشاشة)", style = MaterialTheme.typography.labelLarge, color = SlateText)
                            Text("يظهر بالتناوب بين جميع الإعلانات البينية النشطة", style = MaterialTheme.typography.labelSmall, color = MutedSlate)
                        }
                        Switch(
                            checked = interstitialEnabled,
                            onCheckedChange = { interstitialEnabled = it },
                            modifier = Modifier.testTag("admin_interstitial_enabled_switch")
                        )
                    }

                    if (interstitialEnabled) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("ظهور إعلان بيني عند فتح التطبيق", style = MaterialTheme.typography.labelLarge, color = SlateText)
                                Text("يعرض إعلاناً ترحيبياً للتلاميذ فور دخول المنصة", style = MaterialTheme.typography.labelSmall, color = MutedSlate)
                            }
                            Switch(
                                checked = showOnAppOpen,
                                onCheckedChange = { showOnAppOpen = it },
                                modifier = Modifier.testTag("admin_interstitial_open_switch")
                            )
                        }

                        Text("الفاصل الزمني الأدنى بين الإعلانات البينية:", style = MaterialTheme.typography.labelMedium, color = SlateText)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            val cooldownOptions = listOf(15L to "15 ثانية", 30L to "30 ثانية", 45L to "45 ثانية", 90L to "دقيقة ونصف", 180L to "3 دقائق")
                            items(cooldownOptions) { (sec, label) ->
                                FilterChip(
                                    selected = cooldownSeconds == sec,
                                    onClick = { cooldownSeconds = sec },
                                    label = { Text(label) }
                                )
                            }
                        }

                        Text("تكرار الظهور مع تنقلات التلميذ:", style = MaterialTheme.typography.labelMedium, color = SlateText)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            val actionOptions = listOf(1L to "كل تنقل", 2L to "كل تنقلين", 3L to "كل 3 تنقلات", 5L to "كل 5 تنقلات")
                            items(actionOptions) { (cnt, label) ->
                                FilterChip(
                                    selected = everyActions == cnt,
                                    onClick = { everyActions = cnt },
                                    label = { Text(label) }
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = DividerGray)

                    Text("تبديل إعلانات الشريط السفلي تلقائياً:", style = MaterialTheme.typography.labelMedium, color = SlateText)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val rotateOptions = listOf(5L to "كل 5 ثوانٍ", 8L to "كل 8 ثوانٍ", 12L to "كل 12 ثانية", 20L to "كل 20 ثانية")
                        items(rotateOptions) { (sec, label) ->
                            FilterChip(
                                selected = bannerRotateSeconds == sec,
                                onClick = { bannerRotateSeconds = sec },
                                label = { Text(label) }
                            )
                        }
                    }

                    Text("تكرار الإعلانات داخل الرئيسية:", style = MaterialTheme.typography.labelMedium, color = SlateText)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val intervalOptions = listOf(2L to "كل منشورين", 3L to "كل 3 منشورات", 5L to "كل 5 منشورات")
                        items(intervalOptions) { (cnt, label) ->
                            FilterChip(
                                selected = feedAdInterval == cnt,
                                onClick = { feedAdInterval = cnt },
                                label = { Text(label) }
                            )
                        }
                    }

                    HorizontalDivider(color = DividerGray)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "إعلانات Google AdMob",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = SlateText
                            )
                            Text(
                                "تفعيل شريط البانر والإعلان البيني عبر شبكة AdMob",
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedSlate
                            )
                        }
                        Switch(
                            checked = admobEnabled,
                            onCheckedChange = { admobEnabled = it },
                            modifier = Modifier.testTag("admin_admob_enabled_switch")
                        )
                    }

                    if (admobEnabled) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("بانر AdMob السفلي (Banner)", style = MaterialTheme.typography.labelLarge, color = SlateText)
                            Switch(
                                checked = admobBannerEnabled,
                                onCheckedChange = { admobBannerEnabled = it },
                                modifier = Modifier.testTag("admin_admob_banner_switch")
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("إعلان AdMob البيني (Interstitial)", style = MaterialTheme.typography.labelLarge, color = SlateText)
                            Switch(
                                checked = admobInterstitialEnabled,
                                onCheckedChange = { admobInterstitialEnabled = it },
                                modifier = Modifier.testTag("admin_admob_interstitial_switch")
                            )
                        }

                        OutlinedTextField(
                            value = admobBannerUnitId,
                            onValueChange = { if (it.length <= 80) admobBannerUnitId = it },
                            label = { Text("معرّف وحدة البانر (Banner Unit ID)") },
                            placeholder = { Text(AdSettings.DEFAULT_ADMOB_BANNER_UNIT_ID) },
                            singleLine = true,
                            isError = admobBannerUnitId.isNotBlank() && !AdSettings.isValidAdMobUnitId(admobBannerUnitId),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_admob_banner_id_input")
                        )

                        OutlinedTextField(
                            value = admobInterstitialUnitId,
                            onValueChange = { if (it.length <= 80) admobInterstitialUnitId = it },
                            label = { Text("معرّف وحدة الإعلان البيني (Interstitial Unit ID)") },
                            placeholder = { Text(AdSettings.DEFAULT_ADMOB_INTERSTITIAL_UNIT_ID) },
                            singleLine = true,
                            isError = admobInterstitialUnitId.isNotBlank() && !AdSettings.isValidAdMobUnitId(admobInterstitialUnitId),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_admob_interstitial_id_input")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "تعمل المعرّفات التجريبية الرسمية لـ Google الآن؛ استبدلها بمعرّفات حسابك قبل النشر.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedSlate,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(
                                onClick = {
                                    admobBannerUnitId = AdSettings.DEFAULT_ADMOB_BANNER_UNIT_ID
                                    admobInterstitialUnitId = AdSettings.DEFAULT_ADMOB_INTERSTITIAL_UNIT_ID
                                },
                                modifier = Modifier.testTag("admin_admob_reset_test_ids")
                            ) {
                                Text("معرّفات تجريبية")
                            }
                        }
                    }

                    Button(
                        onClick = {
                            onSaveAdSettings(
                                AdSettings(
                                    interstitialEnabled = interstitialEnabled,
                                    showOnAppOpen = showOnAppOpen,
                                    interstitialCooldownSeconds = cooldownSeconds,
                                    interstitialEveryActions = everyActions,
                                    bannerRotateSeconds = bannerRotateSeconds,
                                    feedAdInterval = feedAdInterval,
                                    admobEnabled = admobEnabled,
                                    admobBannerEnabled = admobBannerEnabled,
                                    admobInterstitialEnabled = admobInterstitialEnabled,
                                    admobBannerUnitId = admobBannerUnitId.trim(),
                                    admobInterstitialUnitId = admobInterstitialUnitId.trim()
                                )
                            )
                        },
                        enabled = !isSubmitting,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("admin_save_ad_settings_button"),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
                    ) {
                        Text("حفظ إعدادات الإعلانات", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // 2. Create New Sponsored Ad Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.Campaign, null, tint = VerifiedGold)
                        Text(
                            text = "نشر إعلان جديد (بيني أو بانر أو داخلية)",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = SlateText
                        )
                    }

                    OutlinedTextField(
                        value = title,
                        onValueChange = { if (it.length <= 100) title = it },
                        label = { Text("عنوان الإعلان") },
                        placeholder = { Text("مثال: دورة مراجعة البكالوريا المكثفة") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_ad_title_input")
                    )

                    OutlinedTextField(
                        value = advertiserName,
                        onValueChange = { if (it.length <= 80) advertiserName = it },
                        label = { Text("اسم المعلن / المؤسسة") },
                        placeholder = { Text("مثال: أكاديمية النجاح") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_ad_advertiser_input")
                    )

                    OutlinedTextField(
                        value = description,
                        onValueChange = { if (it.length <= 350) description = it },
                        label = { Text("وصف الإعلان") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_ad_description_input")
                    )

                    Text("نوع التفاعل مع الإعلان:", style = MaterialTheme.typography.labelLarge, color = SlateText)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = !includeExternalLink,
                            onClick = { includeExternalLink = false },
                            label = { Text("عرض فقط (بدون رابط)") },
                            modifier = Modifier.testTag("admin_ad_display_only_chip")
                        )
                        FilterChip(
                            selected = includeExternalLink,
                            onClick = {
                                includeExternalLink = true
                                if (targetUrl.isBlank()) targetUrl = "https://"
                            },
                            label = { Text("مع رابط خارجي") },
                            modifier = Modifier.testTag("admin_ad_with_link_chip")
                        )
                    }

                    if (includeExternalLink) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = ctaText,
                                onValueChange = { if (it.length <= 40) ctaText = it },
                                label = { Text("نص الزر") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = targetUrl,
                                onValueChange = { if (it.length <= 500) targetUrl = it },
                                label = { Text("الرابط الخارجي") },
                                placeholder = { Text("https://example.com") },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1.6f)
                                    .testTag("admin_ad_url_input")
                            )
                        }
                    }

                    if (imageBitmap != null) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Image(
                                bitmap = imageBitmap!!.asImageBitmap(),
                                contentDescription = "صورة الإعلان",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(140.dp)
                                    .clip(RoundedCornerShape(10.dp))
                            )
                            Surface(
                                color = Color.Black.copy(alpha = 0.6f),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(8.dp)
                            ) {
                                IconButton(
                                    onClick = {
                                        imageBase64 = ""
                                        imageBitmap = null
                                    },
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Icon(Icons.Filled.Close, contentDescription = "إزالة الصورة", tint = Color.White)
                                }
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            imagePicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        enabled = !isEncodingImage,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        if (isEncodingImage) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("جاري تجهيز الصورة...")
                        } else {
                            Icon(Icons.Filled.PhotoLibrary, null, tint = EmeraldGreen)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (imageBitmap == null) "رفع صورة الإعلان (اختياري)" else "تغيير صورة الإعلان")
                        }
                    }

                    Text("مكان عرض الإعلان:", style = MaterialTheme.typography.labelLarge, color = SlateText)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(placementOptions) { slot ->
                            FilterChip(
                                selected = placement == slot,
                                onClick = { placement = slot },
                                label = { Text(slot.labelAr) }
                            )
                        }
                    }

                    Text("الفئة المستهدفة:", style = MaterialTheme.typography.labelLarge, color = SlateText)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(TargetAudience.entries) { a ->
                            FilterChip(
                                selected = audience == a,
                                onClick = { audience = a },
                                label = { Text(a.labelAr) }
                            )
                        }
                    }

                    SelectorDropdown(
                        label = "الولاية المستهدفة",
                        selectedText = if (selectedWilayaCode == 0) {
                            wilayaOptions.first()
                        } else {
                            AlgerianData.wilayas.firstOrNull { it.code == selectedWilayaCode }?.displayName
                                ?: wilayaOptions.first()
                        },
                        options = wilayaOptions,
                        onOptionSelected = { idx ->
                            selectedWilayaCode = if (idx == 0) 0 else AlgerianData.wilayas[idx - 1].code
                        },
                        testTag = "admin_ad_wilaya_dropdown"
                    )

                    SelectorDropdown(
                        label = "السنة والشعبة المستهدفة",
                        selectedText = cohortOptions.firstOrNull { it.first == selectedCohortKey }?.second
                            ?: cohortOptions.first().second,
                        options = cohortOptions.map { it.second },
                        onOptionSelected = { idx ->
                            selectedCohortKey = cohortOptions[idx].first
                        },
                        testTag = "admin_ad_cohort_dropdown"
                    )

                    val urlValid = !includeExternalLink ||
                        (targetUrl.trim().length >= 8 &&
                            (targetUrl.trim().startsWith("https://", ignoreCase = true) ||
                                targetUrl.trim().startsWith("http://", ignoreCase = true)))

                    Button(
                        onClick = {
                            onCreateAd(
                                title,
                                description,
                                advertiserName,
                                if (includeExternalLink) ctaText else "",
                                if (includeExternalLink) targetUrl.trim() else "",
                                imageBase64,
                                placement,
                                audience,
                                selectedWilayaCode,
                                selectedCohortKey
                            ) {
                                title = ""
                                advertiserName = ""
                                description = ""
                                targetUrl = if (includeExternalLink) "https://" else ""
                                imageBase64 = ""
                                imageBitmap = null
                            }
                        },
                        enabled = title.isNotBlank() && advertiserName.isNotBlank() &&
                            description.isNotBlank() && urlValid && !isSubmitting,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("admin_publish_ad_button"),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen)
                    ) {
                        if (isSubmitting) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Filled.Campaign, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("نشر الإعلان المموّل", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "الحملات الإعلانية النشطة والمتوقفة",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = SlateText,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }

        when (adsState) {
            is UiState.Loading -> item {
                Box(Modifier.fillMaxWidth().padding(24.dp), Alignment.Center) {
                    CircularProgressIndicator(color = RoyalBlue)
                }
            }
            is UiState.Error -> item { Text(adsState.message, color = DangerRed) }
            is UiState.Success -> {
                if (adsState.data.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = CardWhite)
                        ) {
                            Text(
                                text = "لا توجد إعلانات مموّلة حالياً.",
                                color = MutedSlate,
                                modifier = Modifier.padding(20.dp)
                            )
                        }
                    }
                } else {
                    items(adsState.data, key = { it.id }) { ad ->
                        val thumb = rememberAsyncBase64Bitmap(ad.imageBase64)
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = CardWhite)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    if (thumb != null) {
                                        Image(
                                            bitmap = thumb,
                                            contentDescription = ad.title,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(52.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = ad.title,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = SlateText
                                        )
                                        val linkTag = if (ad.hasTargetUrl) "${ad.clicksCount} نقرة" else "عرض فقط (بدون رابط)"
                                        Text(
                                            text = "${ad.advertiserName} • $linkTag",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = RoyalBlue
                                        )
                                    }
                                    Switch(
                                        checked = ad.active,
                                        onCheckedChange = { onToggleAdActive(ad.id, it) }
                                    )
                                }

                                val wilayaText = if (ad.targetWilayaCode == 0L) "كل الولايات" else "ولاية ${ad.targetWilayaCode}"
                                val cohortText = if (ad.targetCohortKey == "ALL") "كل التلاميذ" else AlgerianData.cohortLabel(ad.targetCohortKey)
                                val placeText = AdPlacement.entries.firstOrNull { it.name == ad.placement }?.labelAr ?: ad.placement

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "$placeText • $wilayaText • $cohortText",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MutedSlate,
                                        modifier = Modifier.weight(1f),
                                        maxLines = 2
                                    )
                                    OutlinedButton(
                                        onClick = { onDeleteAd(ad.id) },
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Icon(Icons.Filled.DeleteForever, contentDescription = "حذف الإعلان", tint = DangerRed, modifier = Modifier.size(16.dp))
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

