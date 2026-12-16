package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Article
import androidx.compose.material.icons.filled.BatterySaver
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.MarkChatRead
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.Announcement
import com.example.model.AnnouncementPriority
import com.example.model.AppNotification
import com.example.model.NotificationType
import com.example.model.UiState
import com.example.ui.theme.CardWhite
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.EmeraldGreenContainer
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueContainer
import com.example.ui.theme.SlateText
import com.example.ui.theme.SurfaceBackground
import com.example.ui.theme.UserAvatar
import com.example.ui.theme.VerifiedGold
import com.example.ui.theme.VerifiedGoldContainer
import com.example.ui.theme.WarningAmberBorder
import com.example.ui.theme.WarningAmberContainer
import com.example.ui.theme.formatTimestampAr
import com.example.util.AppNotificationHelper

private enum class NotificationFilterTab(val labelAr: String) {
    ALL("الكل"),
    MESSAGES("الرسائل"),
    FOLLOWERS("المتابعون"),
    POSTS_AND_ACTIVITY("المنشورات والتفاعل")
}

@Composable
fun NotificationsScreen(
    notificationsState: UiState<List<AppNotification>>,
    announcements: List<Announcement>,
    onMarkAllRead: (List<AppNotification>) -> Unit,
    onNotificationClick: (AppNotification) -> Unit = {}
) {
    val context = LocalContext.current
    var selectedFilter by remember { mutableStateOf(NotificationFilterTab.ALL) }
    var hasPermission by remember {
        mutableStateOf(AppNotificationHelper.hasNotificationPermission(context))
    }
    var ignoringBattery by remember {
        mutableStateOf(AppNotificationHelper.isIgnoringBatteryOptimizations(context))
    }
    var batteryTipDismissed by remember { mutableStateOf(false) }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted
        if (granted) {
            AppNotificationHelper.ensureChannels(context)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceBackground)
    ) {
        // Android 13+ notification permission opt-in card when not granted
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasPermission) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = RoyalBlueContainer)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.NotificationsActive,
                        contentDescription = null,
                        tint = RoyalBlue,
                        modifier = Modifier.size(28.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "تفعيل إشعارات الهاتف",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = SlateText
                        )
                        Text(
                            text = "اسمح بالإشعارات لتصلك تنبيهات الرسائل والمتابعين والمنشورات فوراً.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedSlate
                        )
                    }
                    Button(
                        onClick = {
                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.testTag("enable_notifications_permission_button")
                    ) {
                        Text("تفعيل", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        } else if (!ignoringBattery && !batteryTipDismissed) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = WarningAmberContainer)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.BatterySaver,
                            contentDescription = null,
                            tint = RoyalBlue,
                            modifier = Modifier.size(24.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "وصول الإشعارات والشاشة مقفلة",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = SlateText
                            )
                            Text(
                                text = "لضمان عدم إيقاف الإشعارات في الخلفية من طرف النظام، استثنِ التطبيق من تحسين البطارية.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedSlate
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = { batteryTipDismissed = true }) {
                            Text("إخفاء")
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Button(
                            onClick = {
                                AppNotificationHelper.openBatteryOptimizationSettings(context)
                                ignoringBattery = AppNotificationHelper.isIgnoringBatteryOptimizations(context)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("battery_optimization_settings_button")
                        ) {
                            Text("إعدادات البطارية", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }

        when (notificationsState) {
            is UiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = RoyalBlue)
                }
            }

            is UiState.Error -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = notificationsState.message,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            is UiState.Success -> {
                val list = notificationsState.data
                val filteredList = remember(list, selectedFilter) {
                    when (selectedFilter) {
                        NotificationFilterTab.ALL -> list
                        NotificationFilterTab.MESSAGES -> list.filter { it.type == NotificationType.MESSAGE.name }
                        NotificationFilterTab.FOLLOWERS -> list.filter { it.type == NotificationType.FOLLOW.name }
                        NotificationFilterTab.POSTS_AND_ACTIVITY -> list.filter {
                            it.type != NotificationType.MESSAGE.name && it.type != NotificationType.FOLLOW.name
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "الإشعارات والتنبيهات",
                        style = MaterialTheme.typography.titleLarge,
                        color = SlateText
                    )
                    if (list.any { !it.read }) {
                        TextButton(onClick = { onMarkAllRead(list) }) {
                            Icon(Icons.Filled.DoneAll, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("تحديد الكل كمقروء")
                        }
                    }
                }

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(NotificationFilterTab.entries) { tab ->
                        val count = when (tab) {
                            NotificationFilterTab.ALL -> list.count { !it.read }
                            NotificationFilterTab.MESSAGES -> list.count { it.type == NotificationType.MESSAGE.name && !it.read }
                            NotificationFilterTab.FOLLOWERS -> list.count { it.type == NotificationType.FOLLOW.name && !it.read }
                            NotificationFilterTab.POSTS_AND_ACTIVITY -> list.count {
                                it.type != NotificationType.MESSAGE.name && it.type != NotificationType.FOLLOW.name && !it.read
                            }
                        }
                        FilterChip(
                            selected = selectedFilter == tab,
                            onClick = { selectedFilter = tab },
                            label = {
                                Text(
                                    text = if (count > 0) "${tab.labelAr} ($count)" else tab.labelAr,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RoyalBlueContainer,
                                selectedLabelColor = RoyalBlue
                            )
                        )
                    }
                }

                if (filteredList.isEmpty() && (selectedFilter != NotificationFilterTab.ALL || announcements.isEmpty())) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.NotificationsNone,
                                contentDescription = null,
                                tint = MutedSlate,
                                modifier = Modifier.size(48.dp)
                            )
                            Text(
                                text = "لا توجد إشعارات جديدة",
                                style = MaterialTheme.typography.titleMedium,
                                color = SlateText
                            )
                            Text(
                                text = "ستظهر هنا تنبيهات الرسائل المباشرة، المتابعين الجدد، المنشورات، والمنافسات.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedSlate
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (selectedFilter == NotificationFilterTab.ALL && announcements.isNotEmpty()) {
                            item {
                                Text(
                                    text = "بلاغات الإدارة الرسمية",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = RoyalBlue,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                            }
                            items(announcements, key = { "ann_${it.id}" }) { ann ->
                                val isImportant = ann.priority == AnnouncementPriority.IMPORTANT.name
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .then(
                                            if (isImportant) {
                                                Modifier.border(1.dp, WarningAmberBorder, RoundedCornerShape(12.dp))
                                            } else {
                                                Modifier
                                            }
                                        ),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isImportant) WarningAmberContainer else CardWhite
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.Top,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Surface(
                                            color = if (isImportant) VerifiedGoldContainer else RoyalBlueContainer,
                                            shape = CircleShape,
                                            modifier = Modifier.size(42.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Filled.Campaign,
                                                    contentDescription = null,
                                                    tint = if (isImportant) VerifiedGold else RoyalBlue,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                            }
                                        }
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = ann.title,
                                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = SlateText,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Surface(
                                                    color = if (isImportant) VerifiedGold else RoyalBlue,
                                                    shape = RoundedCornerShape(8.dp)
                                                ) {
                                                    Text(
                                                        text = if (isImportant) "هام" else "إدارة",
                                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                        color = Color.White,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                            Text(
                                                text = ann.message,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = SlateText
                                            )
                                            Text(
                                                text = "${ann.senderName} • ${formatTimestampAr(ann.createdAt)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MutedSlate
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (filteredList.isNotEmpty()) {
                            item {
                                Text(
                                    text = "النشاطات الشخصية",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MutedSlate,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                                )
                            }
                        }

                        items(filteredList, key = { it.id }) { notif ->
                            val (icon, tint, bg) = when (notif.type) {
                                NotificationType.MESSAGE.name -> Triple(Icons.Filled.MarkChatRead, EmeraldGreen, EmeraldGreenContainer)
                                NotificationType.NEW_POST.name -> Triple(Icons.Filled.Article, RoyalBlue, RoyalBlueContainer)
                                NotificationType.LIKE.name -> Triple(Icons.Filled.ThumbUp, RoyalBlue, RoyalBlueContainer)
                                NotificationType.COMMENT.name -> Triple(Icons.Filled.ChatBubble, EmeraldGreen, EmeraldGreenContainer)
                                NotificationType.ROOM_INVITE.name -> Triple(Icons.Filled.Groups, VerifiedGold, VerifiedGoldContainer)
                                NotificationType.CHALLENGE_INVITE.name -> Triple(Icons.Filled.GraphicEq, EmeraldGreen, EmeraldGreenContainer)
                                else -> Triple(Icons.Filled.PersonAdd, RoyalBlue, RoyalBlueContainer)
                            }
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onNotificationClick(notif) }
                                    .testTag("notification_card_${notif.id}"),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (notif.read) CardWhite else Color(0xFFE7F3FF)
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(modifier = Modifier.size(46.dp)) {
                                        UserAvatar(
                                            fullName = notif.actorName.ifBlank { "م" },
                                            isTeacher = false,
                                            size = 42.dp,
                                            avatarBase64 = notif.actorAvatarBase64
                                        )
                                        Surface(
                                            color = bg,
                                            shape = CircleShape,
                                            modifier = Modifier
                                                .size(20.dp)
                                                .align(Alignment.BottomEnd)
                                                .border(1.5.dp, CardWhite, CircleShape)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = icon,
                                                    contentDescription = null,
                                                    tint = tint,
                                                    modifier = Modifier.size(11.dp)
                                                )
                                            }
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = notif.message,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = if (notif.read) FontWeight.Normal else FontWeight.Bold
                                            ),
                                            color = SlateText
                                        )
                                        Text(
                                            text = formatTimestampAr(notif.createdAt),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MutedSlate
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
